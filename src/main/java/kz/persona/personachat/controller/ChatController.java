package kz.persona.personachat.controller;

import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.converters.models.PageableAsQueryParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import kz.persona.personachat.model.message.ChatMessageEvent;
import kz.persona.personachat.model.response.chat.ChatInfoResponseDto;
import kz.persona.personachat.model.response.message.MessageInfoResponseDto;
import kz.persona.personachat.service.ChatService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/chats")
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public void createChat(@RequestBody ChatMessageEvent event) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwt) {
            chatService.create(event, jwt.getToken().getTokenValue());
        }
    }

    @GetMapping("/my")
    public ResponseEntity<List<ChatInfoResponseDto>> getMyChats() {
        return ResponseEntity.ok(chatService.getMyChats());
    }

    @GetMapping("/users/{userId}/messages")
    @PageableAsQueryParam
    public ResponseEntity<Page<MessageInfoResponseDto>> getChatMessages(@PathVariable Long userId,
                                                                        @Parameter(hidden = true)
                                                                        @PageableDefault(value = 20) Pageable pageable) {
        return ResponseEntity.ok(chatService.getChatMessages(userId, pageable));
    }

    @PostMapping("/users/{userId}/read")
    public ResponseEntity<Void> readChatMessages(@PathVariable Long userId) {
        chatService.read(userId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChat(@PathVariable Long id) {
        chatService.delete(id);
        return ResponseEntity.ok().build();
    }

}
