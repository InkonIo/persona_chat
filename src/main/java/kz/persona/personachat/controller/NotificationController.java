package kz.persona.personachat.controller;

import kz.persona.personachat.model.message.ChatMessageEvent;
import kz.persona.personachat.service.ChatService;
import kz.persona.personachat.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Slf4j
@Controller
@RequiredArgsConstructor
public class NotificationController {

    private final SimpMessagingTemplate simpMessagingTemplate;

    private final ChatService chatService;
    private final MessageService messageService;

    @MessageMapping("/chat")
    public void chat(@Payload ChatMessageEvent chatMessageEvent, Principal principal) {
        log.info("Message received: {}", chatMessageEvent);
        if (principal instanceof JwtAuthenticationToken jwt) {
            chatService.create(chatMessageEvent, jwt.getToken().getTokenValue());
            SecurityContextHolder.getContext().setAuthentication(jwt);
        }
        String destination = "/topic/%s/new".formatted(chatMessageEvent.toUserId());
        simpMessagingTemplate.convertAndSend(destination, chatMessageEvent);
        messageService.sendPush(chatMessageEvent);
    }

}