package com.beebytes.BeeBytes.application.service;

import com.beebytes.BeeBytes.application.dto.response.SeloResponseDTO;
import com.beebytes.BeeBytes.domain.model.entity.Selo;
import com.beebytes.BeeBytes.domain.model.entity.Usuario;
import com.beebytes.BeeBytes.domain.model.enums.StackTutorial;
import com.beebytes.BeeBytes.domain.model.enums.TipoTutorial;
import com.beebytes.BeeBytes.domain.repository.SeloRepository;
import com.beebytes.BeeBytes.domain.repository.UsuarioRepository;
import com.beebytes.BeeBytes.interfaces.exception.RecursoNaoEncontradoException;
import com.beebytes.BeeBytes.interfaces.exception.RegraNegocioException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SeloAppService {

    private final SeloRepository seloRepository;
    private final UsuarioRepository usuarioRepository;

    public SeloAppService(SeloRepository seloRepository, UsuarioRepository usuarioRepository) {
        this.seloRepository = seloRepository;
        this.usuarioRepository = usuarioRepository;
    }


    public SeloResponseDTO conquistar(String emailLogado, String slugTipo, String slugStack) {
        TipoTutorial tipo = TipoTutorial.porSlug(slugTipo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tutorial não encontrado: " + slugTipo));
        StackTutorial stack = StackTutorial.porSlug(slugStack)
                .orElseThrow(() -> new RegraNegocioException("Stack inválida: " + slugStack));
        Long idUsuario = idDoUsuario(emailLogado);

        Selo selo = seloRepository.buscarPorUsuarioETipo(idUsuario, tipo)
                .orElseGet(() -> criar(idUsuario, tipo, stack));
        return SeloResponseDTO.de(selo);
    }

    /** Fixa o selo do tipo informado no perfil e desafixa o anterior (só um fica fixado). */
    @Transactional
    public SeloResponseDTO fixar(String emailLogado, String slugTipo) {
        TipoTutorial tipo = TipoTutorial.porSlug(slugTipo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tutorial não encontrado: " + slugTipo));
        Long idUsuario = idDoUsuario(emailLogado);

        Selo alvo = seloRepository.buscarPorUsuarioETipo(idUsuario, tipo)
                .orElseThrow(() -> new RegraNegocioException("Você ainda não conquistou este selo."));

        Selo fixado = alvo;
        for (Selo s : seloRepository.listarPorUsuario(idUsuario)) {
            boolean deveFicarFixado = s.getId().equals(alvo.getId());
            if (s.isFixado() != deveFicarFixado) {
                Selo atualizado = seloRepository.salvar(copiarComFixado(s, deveFicarFixado));
                if (deveFicarFixado) fixado = atualizado;
            }
        }
        return SeloResponseDTO.de(fixado);
    }

    /** Remove o destaque de todos os selos do usuário (nenhum fica fixado). */
    @Transactional
    public void desafixar(String emailLogado) {
        Long idUsuario = idDoUsuario(emailLogado);
        for (Selo s : seloRepository.listarPorUsuario(idUsuario)) {
            if (s.isFixado()) {
                seloRepository.salvar(copiarComFixado(s, false));
            }
        }
    }

    /** Só selos conquistados (usado na tela de escolher qual fixar). Não inclui o do ADM. */
    public List<SeloResponseDTO> listarDoUsuarioLogado(String emailLogado) {
        return seloRepository.listarPorUsuario(idDoUsuario(emailLogado)).stream()
                .map(SeloResponseDTO::de).toList();
    }

    /** Perfil público: se o usuário é ADM, o selo exclusivo vem primeiro. */
    public List<SeloResponseDTO> listarDoUsuario(Long idUsuario) {
        List<SeloResponseDTO> selos = new ArrayList<>();
        usuarioRepository.buscarPorId(idUsuario)
                .filter(Usuario::ehAdmin)
                .ifPresent(u -> selos.add(SeloResponseDTO.admin()));
        seloRepository.listarPorUsuario(idUsuario).stream()
                .map(SeloResponseDTO::de)
                .forEach(selos::add);
        return selos;
    }

    private Selo criar(Long idUsuario, TipoTutorial tipo, StackTutorial stack) {
        boolean primeiro = seloRepository.listarPorUsuario(idUsuario).stream().noneMatch(Selo::isFixado);
        try {
            return seloRepository.salvar(new Selo(null, idUsuario, tipo, stack, LocalDateTime.now(), primeiro));
        } catch (DataIntegrityViolationException e) {
            // clique duplo / requisições simultâneas: a UNIQUE (id_usuario, tipo) segurou
            return seloRepository.buscarPorUsuarioETipo(idUsuario, tipo).orElseThrow(() -> e);
        }
    }

    private Selo copiarComFixado(Selo s, boolean fixado) {
        return new Selo(s.getId(), s.getIdUsuario(), s.getTipo(), s.getStack(), s.getDataConquista(), fixado);
    }

    // >>> ADAPTE: use o método e o getter reais do seu UsuarioRepository / model Usuario <<<
    private Long idDoUsuario(String email) {
        return usuarioRepository.buscarPorEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"))
                .getId();
    }
}
