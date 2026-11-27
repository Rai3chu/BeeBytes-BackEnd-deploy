package com.beebytes.BeeBytes.application.dto.request;

import jakarta.validation.constraints.*;

public record CriarFeedbackDTO(
        @NotNull Long idProjeto,
        @NotNull Long idAvaliado,
        @NotNull @Min(1) @Max(5) Integer notaTecnica,
        @NotBlank @Size(max = 2000) String comentario
) {}