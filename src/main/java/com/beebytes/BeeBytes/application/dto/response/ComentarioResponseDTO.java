package com.beebytes.BeeBytes.application.dto.response;

import java.time.Instant;

public record ComentarioResponseDTO(
        Long idComentario,
        Long idPostagem,
        String conteudo,
        Instant dataComentario,
        AutorResponseDTO autor
) {}
