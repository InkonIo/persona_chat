package kz.persona.personachat.model.message;

import io.swagger.v3.oas.annotations.media.Schema;

public record ChatMessageEvent(
        @Schema(description = "Идентификатор пользователя который отправляет сообщение")
        Long toUserId,
        @Schema(description = "Текст сообщения")
        String text,
        @Schema(description = "Идентификатор пользователя который получает сообщение")
        Long fromUserId
) {
}