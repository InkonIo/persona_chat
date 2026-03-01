package kz.persona.personachat.model.response.dictionaries;

import io.swagger.v3.oas.annotations.media.Schema;

public record DictDto(
        @Schema(description = "Идентификатор справочника", example = "1")
        Long id,
        @Schema(description = "Название справочника", example = "Алматы")
        String name,
        @Schema(description = "Код справочника", example = "ALMATY")
        String code
) {
}
