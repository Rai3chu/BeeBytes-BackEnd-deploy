package com.beebytes.BeeBytes.application.dto.response;

import com.beebytes.BeeBytes.domain.model.enums.TipoUsuario;

public record UsuarioResponseDTO(
        Long id,
        String nome,
        String email,
        String descricao,
        String fotoPerfil,
        String linkGithub,
        TipoUsuario tipoUsuario,
        boolean admin
) {
    public UsuarioResponseDTO(Long id, String nome, String email, String descricao,
                              String fotoPerfil, String linkGithub, TipoUsuario tipoUsuario) {
        this(id, nome, email, descricao, fotoPerfil, linkGithub, tipoUsuario,
                tipoUsuario == TipoUsuario.ADMIN);
    }
}