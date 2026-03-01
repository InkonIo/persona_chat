package kz.persona.personachat.model.response.message;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import kz.persona.personachat.model.response.user.ProfileResponseDto;

import java.time.LocalDateTime;

public record MessageInfoResponseDto(
        @Schema(description = "Идентификатор сообщения")
        Long id,
        @Schema(description = "Текст сообщения")
        String text,
        @Schema(description = "Идентификатор пользователя который отправил сообщения")
        ProfileResponseDto sender,
        @Schema(description = "Идентификатор пользователя который получил сообщения")
        ProfileResponseDto receiver,
        @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss")
        @JsonDeserialize(using = LocalDateTimeDeserializer.class)
        @JsonSerialize(using = LocalDateTimeSerializer.class)
        @Schema(description = "Дата регистрации", example = "22.02.2024 15:50:45")
        LocalDateTime createdAt
) {
}
