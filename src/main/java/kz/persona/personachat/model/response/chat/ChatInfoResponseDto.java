package kz.persona.personachat.model.response.chat;

import io.swagger.v3.oas.annotations.media.Schema;
import kz.persona.personachat.model.enumaration.ChatType;
import kz.persona.personachat.model.response.user.ProfileResponseDto;
import kz.persona.personachat.model.response.message.MessageInfoResponseDto;

public record ChatInfoResponseDto(
        @Schema(description = "Идентификатор чата")
        Long id,
        @Schema(description = "Тип чата")
        ChatType type,
        @Schema(description = "Название чата")
        String name,
        @Schema(description = "Идентификатор пользователя с которым ведется чат")
        ProfileResponseDto user,
        @Schema(description = "Последнее сообщение")
        MessageInfoResponseDto lastMessage,
        @Schema(description = "Количество непрочитанных сообщение")
        Long unreadCount
) {
}
