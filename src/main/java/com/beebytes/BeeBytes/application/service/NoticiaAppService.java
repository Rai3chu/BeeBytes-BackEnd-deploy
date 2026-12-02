package com.beebytes.BeeBytes.application.service;

import com.beebytes.BeeBytes.application.dto.request.CriarNoticiaDTO;
import com.beebytes.BeeBytes.application.dto.response.NoticiaResponseDTO;
import com.beebytes.BeeBytes.domain.model.entity.Noticia;
import com.beebytes.BeeBytes.domain.model.entity.Usuario;
import com.beebytes.BeeBytes.domain.repository.NoticiaRepository;
import com.beebytes.BeeBytes.domain.repository.UsuarioRepository;
import com.beebytes.BeeBytes.infrastructure.storage.FotoStorageService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class NoticiaAppService {

    private final NoticiaRepository noticiaRepository;
    private final UsuarioRepository usuarioRepository;

    private final FotoStorageService fotoStorageService;


    public NoticiaAppService(NoticiaRepository noticiaRepository,
                             UsuarioRepository usuarioRepository,
                             FotoStorageService fotoStorageService) {
        this.noticiaRepository = noticiaRepository;
        this.usuarioRepository = usuarioRepository;
        this.fotoStorageService = fotoStorageService;
    }

    @Transactional
    public NoticiaResponseDTO criar(String emailAutor, CriarNoticiaDTO dto, MultipartFile imagem) {
        Usuario autor = usuarioRepository.buscarPorEmail(emailAutor)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuário não encontrado"));

        if (!autor.podePublicarNoticias()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Apenas contas de noticiário podem publicar notícias");
        }

        String imagemUrl = (imagem != null && !imagem.isEmpty())
                ? fotoStorageService.enviar(imagem, "beebytes/noticias")
                : null;

        Noticia noticia = Noticia.builder()
                .titulo(dto.titulo())
                .conteudo(dto.conteudo())
                .dataPostagem(LocalDateTime.now())
                .idCriador(autor.getId())
                .imagemUrl(imagemUrl)
                .build();

        return paraResponse(noticiaRepository.salvar(noticia), autor);
    }

    @Transactional(readOnly = true)
    public List<NoticiaResponseDTO> listar() {
        Map<Long, Usuario> cacheAutores = new HashMap<>();
        return noticiaRepository.listarTodas().stream()
                .map(n -> paraResponse(n, cacheAutores))
                .toList();
    }

    @Transactional(readOnly = true)
    public NoticiaResponseDTO buscarPorId(Long id) {
        return noticiaRepository.buscarPorId(id)
                .map(n -> paraResponse(n, new HashMap<>()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Notícia não encontrada"));
    }

    @Transactional
    public void deletar(String emailUsuario, Long id) {
        Usuario usuario = usuarioRepository.buscarPorEmail(emailUsuario)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuário não encontrado"));

        Noticia noticia = noticiaRepository.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Notícia não encontrada"));

        // Só quem criou a notícia pode excluí-la
        if (!Objects.equals(usuario.getId(), noticia.getIdCriador())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Você só pode excluir as suas próprias notícias");
        }

        noticiaRepository.deletar(id);
    }

    private NoticiaResponseDTO paraResponse(Noticia n, Map<Long, Usuario> cacheAutores) {
        Usuario autor = n.getIdCriador() == null
                ? null
                : cacheAutores.computeIfAbsent(
                n.getIdCriador(),
                idCriador -> usuarioRepository.buscarPorId(idCriador).orElse(null));
        return paraResponse(n, autor);
    }

    private NoticiaResponseDTO paraResponse(Noticia n, Usuario autor) {
        return new NoticiaResponseDTO(
                n.getIdNoticia(),
                n.getTitulo(),
                n.getConteudo(),
                n.getDataPostagem(),
                n.getIdCriador(),
                autor != null ? autor.getNome() : null,
                autor != null ? autor.getFotoPerfil() : null,
                autor != null && autor.ehAdmin(),
                n.getImagemUrl()
        );
    }
}