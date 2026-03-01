package kz.persona.personachat.service.impl;

import kz.persona.personachat.client.PersonaCoreClient;
import kz.persona.personachat.exception.PersonaChatException;
import kz.persona.personachat.mapper.message.MessageMapper;
import kz.persona.personachat.model.entity.Chat;
import kz.persona.personachat.model.entity.ChatMember;
import kz.persona.personachat.model.entity.Message;
import kz.persona.personachat.model.entity.MessageStatus;
import kz.persona.personachat.model.enumaration.ChatType;
import kz.persona.personachat.model.message.ChatMessageEvent;
import kz.persona.personachat.model.response.UserInfoResponseDto;
import kz.persona.personachat.model.response.chat.ChatInfoResponseDto;
import kz.persona.personachat.model.response.message.MessageInfoResponseDto;
import kz.persona.personachat.model.response.user.ProfileResponseDto;
import kz.persona.personachat.repository.ChatMemberRepository;
import kz.persona.personachat.repository.ChatRepository;
import kz.persona.personachat.repository.MessageRepository;
import kz.persona.personachat.repository.MessageStatusRepository;
import kz.persona.personachat.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChatServiceImpl implements ChatService {

    private static final String USER_NOT_FOUND = "Не найден пользователь";

    private final ChatRepository chatRepository;
    private final MessageRepository messageRepository;
    private final ChatMemberRepository chatMemberRepository;
    private final MessageStatusRepository messageStatusRepository;

    private final PersonaCoreClient personaCoreClient;

    private final MessageMapper messageMapper;

    @Override
    @Transactional
    public void create(ChatMessageEvent chatMessageEvent, String tokenValue) {
        Long fromUserId = chatMessageEvent.fromUserId();
        Long toUserId = chatMessageEvent.toUserId();

        Chat chat = chatRepository.getChatBetweenTwoUsers(fromUserId, toUserId)
                .orElseGet(() -> {
                            Chat newChat = Chat.builder()
                                    .type(ChatType.PRIVATE)
                                    .createdBy(fromUserId)
                                    .build();
                            return chatRepository.save(newChat);
                        }
                );
        this.updateChatMember(chat, toUserId);
        this.updateChatMember(chat, fromUserId);

        Message message = Message.builder()
                .chat(chat)
                .messageText(chatMessageEvent.text())
                .senderId(fromUserId)
                .receiverId(toUserId)
                .build();
        Message savedMessage = messageRepository.save(message);
        this.createMessageStatus(savedMessage, fromUserId, Boolean.TRUE);
        this.createMessageStatus(savedMessage, toUserId, Boolean.FALSE);
    }

    @Override
    public List<ChatInfoResponseDto> getMyChats() {
        UserInfoResponseDto userInfoResponseDto = Optional.ofNullable(personaCoreClient.getMe())
                .filter(resp -> resp.getStatusCode().is2xxSuccessful())
                .map(HttpEntity::getBody)
                .orElseThrow(() -> new PersonaChatException(USER_NOT_FOUND));
        Long meId = userInfoResponseDto.id();
        return chatRepository.getUserChats(meId)
                .stream()
                .map(c -> this.getChatInfo(c, meId))
                .toList();
    }

    @Override
    public Page<MessageInfoResponseDto> getChatMessages(Long userId, Pageable pageable) {
        UserInfoResponseDto userInfoResponseDto = Optional.ofNullable(personaCoreClient.getMe())
                .filter(resp -> resp.getStatusCode().is2xxSuccessful())
                .map(HttpEntity::getBody)
                .orElseThrow(() -> new PersonaChatException(USER_NOT_FOUND));
        Long meId = userInfoResponseDto.id();
        return chatRepository.getChatBetweenTwoUsers(meId, userId)
                .map(c -> messageRepository.getChatMessages(c, meId, pageable))
                .map(p -> p.map(messageMapper::map))
                .orElse(new PageImpl<>(Collections.emptyList(), PageRequest.of(0, pageable.getPageSize()), 0));
    }

    @Override
    @Transactional
    public void read(Long userId) {
        UserInfoResponseDto userInfoResponseDto = Optional.ofNullable(personaCoreClient.getMe())
                .filter(resp -> resp.getStatusCode().is2xxSuccessful())
                .map(HttpEntity::getBody)
                .orElseThrow(() -> new PersonaChatException(USER_NOT_FOUND));
        Long meId = userInfoResponseDto.id();
        chatRepository.getChatBetweenTwoUsers(meId, userId)
                .map(c -> messageStatusRepository.findAllByMessageChatAndUserIdAndIsVisibleIsTrueAndIsReadIsFalse(c, meId))
                .orElseGet(ArrayList::new)
                .forEach(ms -> {
                    ms.setIsRead(Boolean.TRUE);
                    messageStatusRepository.save(ms);
                });
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Chat chat = this.getById(id);
        UserInfoResponseDto userInfoResponseDto = Optional.ofNullable(personaCoreClient.getMe())
                .filter(resp -> resp.getStatusCode().is2xxSuccessful())
                .map(HttpEntity::getBody)
                .orElseThrow(() -> new PersonaChatException(USER_NOT_FOUND));
        List<MessageStatus> allUnreadMessageStatuses = messageStatusRepository.findAllByMessageChatAndUserIdAndIsVisibleIsTrue(chat, userInfoResponseDto.id());
        allUnreadMessageStatuses.forEach(ms -> ms.setIsVisible(Boolean.FALSE));
        messageStatusRepository.saveAll(allUnreadMessageStatuses);
    }

    private Chat getById(Long id) {
        return chatRepository.findById(id)
                .orElseThrow(() -> new PersonaChatException("Чат не найден"));
    }

    private ChatInfoResponseDto getChatInfo(Chat chat, Long meId) {
        MessageInfoResponseDto message = messageRepository.findLastMessageOfChat(chat)
                .map(messageMapper::map)
                .orElse(null);
        ProfileResponseDto user = Optional.ofNullable(message)
                .map(m -> {
                    if (Objects.nonNull(m.sender()) && !meId.equals(m.sender().id())) {
                        return m.sender();
                    }
                    if (Objects.nonNull(m.receiver()) && !meId.equals(m.receiver().id())) {
                        return m.receiver();
                    }
                    return null;
                })
                .orElse(null);
        return new ChatInfoResponseDto(chat.getId(), chat.getType(), chat.getName(),
                user,
                message,
                messageRepository.countUnreadCount(chat, meId)
        );
    }

    private void updateChatMember(Chat chat, Long userId) {
        ChatMember chatMember = chatMemberRepository.findByChatAndUserId(chat, userId)
                .orElseGet(() -> {
                    ChatMember newChatMember = ChatMember.builder()
                            .chat(chat)
                            .userId(userId)
                            .joinedAt(LocalDateTime.now())
                            .isDeleted(Boolean.FALSE)
                            .build();
                    return chatMemberRepository.save(newChatMember);
                });
        if (Boolean.TRUE.equals(chatMember.getIsDeleted())) {
            chatMember.setIsDeleted(Boolean.FALSE);
            chatMemberRepository.save(chatMember);
        }
    }

    private void createMessageStatus(Message message, Long userId, Boolean isRead) {
        messageStatusRepository.save(MessageStatus.builder()
                .message(message)
                .userId(userId)
                .isRead(isRead)
                .isVisible(Boolean.TRUE)
                .build());
    }
}
