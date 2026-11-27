package com.beebytes.BeeBytes.application.service;

import com.beebytes.BeeBytes.application.dto.request.CriarComentarioDTO;
import com.beebytes.BeeBytes.application.dto.response.AutorResponseDTO;
import com.beebytes.BeeBytes.application.dto.response.ComentarioResponseDTO;
import com.beebytes.BeeBytes.domain.model.entity.Comentario;
import com.beebytes.BeeBytes.domain.model.entity.Usuario;
import com.beebytes.BeeBytes.domain.repository.ComentarioRepository;
import com.beebytes.BeeBytes.domain.repository.PostagemRepository;
import com.beebytes.BeeBytes.domain.repository.UsuarioRepository;
import com.beebytes.BeeBytes.interfaces.exception.PostagemNaoEncontradaException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ComentarioAppService {

    public static final int LIMITE_CONTEUDO = 1000;
    private static final int TAMANHO_MAXIMO_PAGINA = 50;

    private final ComentarioRepository comentarioRepository;
    private final PostagemRepository postagemRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public ComentarioResponseDTO criar(String emailAutor, Long idPostagem, CriarComentarioDTO dto) {
        String conteudo = validarConteudo(dto.conteudo());

        Usuario autor = usuarioRepository.buscarPorEmail(emailAutor)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
        garantirQuePostagemExiste(idPostagem);


        Comentario novo = new Comentario(null, idPostagem, conteudo, Instant.now(), autor.getId());

        return paraResponse(comentarioRepository.salvar(novo), autor);
    }

    @Transactional(readOnly = true)
    public List<ComentarioResponseDTO> listar(Long idPostagem, int pagina, int tamanho) {
        garantirQuePostagemExiste(idPostagem);

        int paginaValida = Math.max(pagina, 0);
        int tamanhoValido = Math.min(Math.max(tamanho, 1), TAMANHO_MAXIMO_PAGINA);

        Map<Long, Usuario> autores = new HashMap<>();
        return comentarioRepository.listarPorPostagem(idPostagem, paginaValida, tamanhoValido).stream()
                .map(c -> paraResponse(c, autores.computeIfAbsent(c.getIdUsuario(), this::buscarUsuario)))
                .toList();
    }

    private void garantirQuePostagemExiste(Long idPostagem) {
        if (!postagemRepository.existePorId(idPostagem)) {
            throw new PostagemNaoEncontradaException(idPostagem);
        }
    }

    private String validarConteudo(String conteudo) {
        if (conteudo == null || conteudo.isBlank()) {
            throw new IllegalArgumentException("O comentário não pode estar vazio.");
        }
        String limpo = conteudo.strip();
        if (limpo.length() > LIMITE_CONTEUDO) {
            throw new IllegalArgumentException(
                    "O comentário pode ter no máximo " + LIMITE_CONTEUDO + " caracteres.");
        }
        return limpo;
    }

    private Usuario buscarUsuario(Long idUsuario) {
        return usuarioRepository.buscarPorId(idUsuario).orElse(null);
    }

    private ComentarioResponseDTO paraResponse(Comentario c, Usuario autor) {
        String nome = autor != null ? autor.getNome() : "Usuário removido";


        AutorResponseDTO autorDto = new AutorResponseDTO(c.getIdUsuario(), nome, null, null);

        return new ComentarioResponseDTO(
                c.getIdComentario(),
                c.getIdPostagem(),
                c.getConteudo(),
                c.getDataComentario(),
                autorDto
        );
    }
}