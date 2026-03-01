package kz.persona.personachat.model.response.user;

import io.swagger.v3.oas.annotations.media.Schema;

public record ProfileResponseDto(
        @Schema(description = "Идентификатор пользователя", example = "1")
        Long id,
        @Schema(description = "Полное имя", example = "Тест тестов тестович")
        String fullName,
        @Schema(description = "Фотография пользователя", example = "https://persona.com.s3.amazonaws.com/987119ea-c4f3-478f-a716-0ef403d531b5")
        String imageUrl
) {
}
