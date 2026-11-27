package com.beebytes.BeeBytes.infrastructure.security;

import com.beebytes.BeeBytes.domain.repository.UsuarioRepository;
import com.beebytes.BeeBytes.interfaces.exception.AcessoNegadoException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/** Converte o usuário autenticado (e-mail do token) no id do usuário. */
@Component
public class UsuarioLogadoResolver {

    private final UsuarioRepository usuarioRepository;

    public UsuarioLogadoResolver(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Long id(Authentication auth) {
        return usuarioRepository.buscarPorEmail(auth.getName())
                .orElseThrow(() -> new AcessoNegadoException("Usuário não autenticado."))
                .getId();
    }
}