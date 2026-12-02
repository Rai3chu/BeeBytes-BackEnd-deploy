package com.beebytes.BeeBytes.application.dto.response;

import java.time.LocalDateTime;

public record NoticiaResponseDTO(
        Long idNoticia,
        String titulo,
        String conteudo,
        LocalDateTime dataPostagem,
        Long idCriador,
        String nomeAutor,
        String fotoAutor,
        boolean autorAdmin
) {
    public NoticiaResponseDTO(Long idNoticia, String titulo, String conteudo,
                              LocalDateTime dataPostagem, Long idCriador,
                              String nomeAutor, String fotoAutor) {
        this(idNoticia, titulo, conteudo, dataPostagem, idCriador, nomeAutor, fotoAutor, false);
    }
}