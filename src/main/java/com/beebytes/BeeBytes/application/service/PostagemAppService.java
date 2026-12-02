package com.beebytes.BeeBytes.application.service;

import com.beebytes.BeeBytes.application.dto.response.AutorResponseDTO;
import com.beebytes.BeeBytes.application.dto.response.PostagemResponseDTO;
import com.beebytes.BeeBytes.application.dto.request.CriarPostagemDTO;
import com.beebytes.BeeBytes.domain.model.entity.Postagem;
import com.beebytes.BeeBytes.domain.model.entity.Usuario;
import com.beebytes.BeeBytes.domain.repository.PostagemRepository;
import com.beebytes.BeeBytes.domain.repository.UsuarioRepository;
import com.beebytes.BeeBytes.domain.repository.CurtidaRepository;
import com.beebytes.BeeBytes.domain.repository.ComentarioRepository;
import com.beebytes.BeeBytes.infrastructure.storage.FotoStorageService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class PostagemAppService {

    public static final int LIMITE_CONTEUDO = 3000;
    private static final int TAMANHO_MAXIMO_PAGINA = 50;

    private final PostagemRepository postagemRepository;
    private final UsuarioRepository usuarioRepository;


    private final CurtidaRepository curtidaRepository;
    private final ComentarioRepository comentarioRepository;

    private final FotoStorageService fotoStorageService;

    public PostagemAppService(PostagemRepository postagemRepository,
                              UsuarioRepository usuarioRepository,
                              CurtidaRepository curtidaRepository,
                              ComentarioRepository comentarioRepository,
                              FotoStorageService fotoStorageService) {
        this.postagemRepository = postagemRepository;
        this.usuarioRepository = usuarioRepository;
        this.curtidaRepository = curtidaRepository;
        this.comentarioRepository = comentarioRepository;
        this.fotoStorageService = fotoStorageService;
    }

    @Transactional
    public PostagemResponseDTO criar(String emailAutor, CriarPostagemDTO dto, MultipartFile imagem) {
        boolean temImagem = imagem != null && !imagem.isEmpty();
        String conteudo = validarConteudo(dto.conteudo(), temImagem);

        Usuario autor = usuarioRepository.buscarPorEmail(emailAutor)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        String imagemUrl = temImagem
                ? fotoStorageService.enviar(imagem, "beebytes/postagens")
                : null;

        Postagem nova = new Postagem(null, autor.getId(), conteudo, Instant.now(), imagemUrl);
        return paraResponse(postagemRepository.salvar(nova), autor);
    }

    @Transactional(readOnly = true)
    public List<PostagemResponseDTO> listarFeed(int pagina, int tamanho) {
        int paginaValida = Math.max(pagina, 0);
        int tamanhoValido = Math.min(Math.max(tamanho, 1), TAMANHO_MAXIMO_PAGINA);

        Map<Long, Usuario> autores = new HashMap<>();
        return postagemRepository.listarRecentes(paginaValida, tamanhoValido).stream()
                .map(p -> paraResponse(p,
                        autores.computeIfAbsent(p.getIdUsuario(), this::buscarUsuario)))
                .toList();
    }

    private String validarConteudo(String conteudo, boolean temImagem) {
        if (conteudo == null || conteudo.isBlank()) {
            if (temImagem) return "";   // post só com imagem
            throw new IllegalArgumentException("A postagem não pode estar vazia.");
        }
        String limpo = conteudo.strip();
        if (limpo.length() > LIMITE_CONTEUDO) {
            throw new IllegalArgumentException(
                    "A postagem pode ter no máximo " + LIMITE_CONTEUDO + " caracteres.");
        }
        return limpo;
    }

    private Usuario buscarUsuario(Long idUsuario) {
        return usuarioRepository.buscarPorId(idUsuario).orElse(null);
    }

    private PostagemResponseDTO paraResponse(Postagem p, Usuario autor) {
        String nome = autor != null ? autor.getNome() : "Usuário removido";
        String descricao = autor != null ? autor.getDescricao() : null;
        String foto = autor != null ? autor.getFotoPerfil() : null;

        boolean admin = autor != null && autor.ehAdmin();
        AutorResponseDTO autorDto = new AutorResponseDTO(p.getIdUsuario(), nome, descricao, foto, admin);

        int totalCurtidas = (int) curtidaRepository.contarPorPostagem(p.getId());
        int totalComentarios = (int) comentarioRepository.contarPorPostagem(p.getId());

        return new PostagemResponseDTO(p.getId(), p.getConteudo(), p.getDataCriacao(),
                autorDto, totalCurtidas, totalComentarios, p.getImagemUrl());
    }

    @Transactional
    public void deletarPostagem(String emailUsuario, Long postagemId) {
        Postagem postagem = postagemRepository.buscarPorId(postagemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Postagem não encontrada"));

        Usuario usuarioLogado = usuarioRepository.buscarPorEmail(emailUsuario)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado."));

        boolean ehAutor = Objects.equals(postagem.getIdUsuario(), usuarioLogado.getId());
        if (!ehAutor && !usuarioLogado.ehAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não tem permissão para deletar esta postagem");
        }

        postagemRepository.deletarPorId(postagemId);
    }
}