package com.beebytes.BeeBytes.application.dto.response;

import java.time.Instant;

public record PostagemResponseDTO(
        Long id,
        String conteudo,
        Instant dataCriacao,
        AutorResponseDTO autor,
        int curtidas,
        int comentarios,
        String imagemUrl
) { }
