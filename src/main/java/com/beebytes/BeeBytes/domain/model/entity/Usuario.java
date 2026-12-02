package com.beebytes.BeeBytes.domain.model.entity;

import com.beebytes.BeeBytes.domain.model.enums.TipoUsuario;
import jakarta.persistence.*;
import lombok.*;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Usuario {

    private Long id;
    private String nome;
    private String email;
    private String senha;
    private String fotoPerfil;
    private String descricao;
    private String linkGithub;
    private String githubId;
    private String googleId;
    private TipoUsuario tipoUsuario;

    // --- Métodos de Edição ---

    public void atualizarNome(String novoNome) {
        if (novoNome == null || novoNome.isBlank()) {
            throw new IllegalArgumentException("O nome não pode ser vazio.");
        }
        this.nome = novoNome;
    }

    public void atualizarEmail(String novoEmail) {
        if (novoEmail == null || !novoEmail.contains("@")) {
            throw new IllegalArgumentException("O e-mail fornecido é inválido.");
        }
        this.email = novoEmail;
    }

    public void atualizarSenha(String novaSenhaCriptografada) {
        if (novaSenhaCriptografada == null || novaSenhaCriptografada.isBlank()) {
            throw new IllegalArgumentException("A nova senha não pode ser vazia.");
        }
        this.senha = novaSenhaCriptografada;
    }

    public void atualizarFotoPerfil(String novaFoto) {
        if (novaFoto == null || novaFoto.isBlank()) {
            throw new IllegalArgumentException("A foto enviada é inválida.");
        }
        this.fotoPerfil = novaFoto;
    }

    public void atualizarDescricao(String novaDescricao){
        this.descricao = novaDescricao;
    }

    public void atualizarLinkGithub(String novoLink) {
        if (novoLink == null || novoLink.isBlank()) {
            this.linkGithub = null;
            return;
        }

        String regexGithub = "^https://(www\\.)?github\\.com/[a-zA-Z0-9_-]+/?$";

        if (!novoLink.matches(regexGithub)) {
            throw new IllegalArgumentException("O link informado não é um perfil válido do GitHub.");
        }

        this.linkGithub = novoLink;
    }

    public boolean ehAdmin() {
        return this.tipoUsuario == TipoUsuario.ADMIN;
    }

    public boolean podePublicarNoticias() {
        return this.tipoUsuario == TipoUsuario.NOTICIARIO
                || this.tipoUsuario == TipoUsuario.ADMIN;
    }
}
