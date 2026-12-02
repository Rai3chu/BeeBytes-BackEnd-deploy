package com.beebytes.BeeBytes.application.dto.response;

public record AutorResponseDTO(
        Long id,
        String nome,
        String descricao,
        String fotoUrl,
        boolean admin
) {
    public AutorResponseDTO(Long id, String nome, String descricao, String fotoUrl) {
        this(id, nome, descricao, fotoUrl, false);
    }
}