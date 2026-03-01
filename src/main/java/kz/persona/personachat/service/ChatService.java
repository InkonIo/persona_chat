package kz.persona.personachat.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import kz.persona.personachat.model.message.ChatMessageEvent;
import kz.persona.personachat.model.response.chat.ChatInfoResponseDto;
import kz.persona.personachat.model.response.message.MessageInfoResponseDto;

import java.util.List;

public interface ChatService {

    void create(ChatMessageEvent chatMessageEvent, String tokenValue);

    List<ChatInfoResponseDto> getMyChats();

    Page<MessageInfoResponseDto> getChatMessages(Long id, Pageable pageable);

    void read(Long id);

    void delete(Long id);
}
