package kz.persona.personachat.service.impl;

import kz.persona.personachat.client.ExpoGoFeignClient;
import kz.persona.personachat.client.PersonaCoreClient;
import kz.persona.personachat.model.message.ChatMessageEvent;
import kz.persona.personachat.model.request.NotificationRequestDto;
import kz.persona.personachat.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final PersonaCoreClient personaCoreClient;
    private final ExpoGoFeignClient expoGoFeignClient;

    @Override
    public void sendPush(ChatMessageEvent event) {
        try {
            List<String> pushTokens = Optional.ofNullable(personaCoreClient.getUserPushTokens(event.toUserId()))
                    .filter(resp -> resp.getStatusCode().is2xxSuccessful())
                    .map(HttpEntity::getBody)
                    .orElse(Collections.emptyList());
            if (pushTokens.isEmpty()) {
                log.warn("Token empty for user: {}", event.toUserId());
            }
            NotificationRequestDto notificationRequestDto = NotificationRequestDto.builder()
                    .title("Новое сообщение")
                    .body(event.text())
                    .to(pushTokens)
                    .data(Map.of(
                                    "screen", "chat/%s".formatted(event.fromUserId())
                            )
                    )
                    .build();
            expoGoFeignClient.sendPush(notificationRequestDto);
        } catch (Exception ex) {
            log.error("Error while sending push notification", ex);
        }
    }
}
