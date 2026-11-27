package com.beebytes.BeeBytes.application.dto.response;

import java.time.LocalDateTime;

public record NoticiaResponseDTO(
        Long idNoticia,
        String titulo,
        String conteudo,
        LocalDateTime dataPostagem,
        Long idCriador
) {}
