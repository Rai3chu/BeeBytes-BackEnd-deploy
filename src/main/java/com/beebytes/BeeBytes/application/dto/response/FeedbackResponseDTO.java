package com.beebytes.BeeBytes.application.dto.response;

import java.time.LocalDateTime;

public record FeedbackResponseDTO(
        Long idFeedback,
        Long idProjeto,
        Long idAvaliador,
        Long idAvaliado,
        Integer notaTecnica,
        String comentario,
        LocalDateTime dataEnvio
) {}