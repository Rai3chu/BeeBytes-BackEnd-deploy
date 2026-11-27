package com.beebytes.BeeBytes.application.service;

import com.beebytes.BeeBytes.application.dto.request.MensagemChatRequestDTO;
import com.beebytes.BeeBytes.application.dto.response.MensagemChatResponseDTO;
import com.beebytes.BeeBytes.domain.model.entity.MensagemChat;
import com.beebytes.BeeBytes.domain.repository.MensagemChatRepository;
import com.beebytes.BeeBytes.infrastructure.security.UsuarioLogadoResolver;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** Orquestra a regra de negócio do chat: define autor (via JWT) e data de envio, e consulta o repositório de domínio. */
@Service
public class MensagemChatService {

    private final MensagemChatRepository repository;
    private final UsuarioLogadoResolver usuarioLogadoResolver;

    public MensagemChatService(MensagemChatRepository repository,
                               UsuarioLogadoResolver usuarioLogadoResolver) {
        this.repository = repository;
        this.usuarioLogadoResolver = usuarioLogadoResolver;
    }

    @Transactional
    public MensagemChatResponseDTO enviar(Long idProjeto, MensagemChatRequestDTO request) {
        // TODO: validar que o projeto existe e que o usuário é membro/criador dele.
        MensagemChat mensagem = new MensagemChat();
        mensagem.setIdProjeto(idProjeto);
        mensagem.setIdUsuario(obterIdUsuarioLogado());   // nunca vem do body
        mensagem.setConteudo(request.conteudo().trim());
        mensagem.setDataEnvio(LocalDateTime.now());      // definido pelo servidor

        return MensagemChatResponseDTO.from(repository.salvar(mensagem));
    }

    @Transactional(readOnly = true)
    public List<MensagemChatResponseDTO> listarPorProjeto(Long idProjeto) {
        // TODO: validar que o usuário logado participa do projeto.
        return repository.listarPorProjeto(idProjeto).stream()
                .map(MensagemChatResponseDTO::from)
                .toList();
    }

    private Long obterIdUsuarioLogado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new IllegalStateException("Usuário não autenticado");
        }
        return usuarioLogadoResolver.id(auth);
    }
}