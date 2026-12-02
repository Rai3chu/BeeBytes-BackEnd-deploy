package com.beebytes.BeeBytes.application.dto.response;

public record MembroProjetoDTO(Long id, String nome, String fotoPerfil, boolean lider, boolean admin) {
    public MembroProjetoDTO(Long id, String nome, String fotoPerfil, boolean lider) {
        this(id, nome, fotoPerfil, lider, false);
    }
}