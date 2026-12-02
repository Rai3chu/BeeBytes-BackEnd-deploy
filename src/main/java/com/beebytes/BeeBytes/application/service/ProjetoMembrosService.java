package com.beebytes.BeeBytes.application.service;

import com.beebytes.BeeBytes.application.dto.response.MembroProjetoDTO;
import com.beebytes.BeeBytes.domain.model.entity.Candidatura;
import com.beebytes.BeeBytes.domain.model.entity.Projeto;
import com.beebytes.BeeBytes.domain.model.enums.StatusCandidatura;
import com.beebytes.BeeBytes.domain.repository.CandidaturaRepository;
import com.beebytes.BeeBytes.domain.repository.ProjetoRepository;
import com.beebytes.BeeBytes.domain.repository.UsuarioRepository;
import com.beebytes.BeeBytes.interfaces.exception.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Membros = criador do projeto + candidatos com candidatura APROVADA. */
@Service
public class ProjetoMembrosService {

    private final ProjetoRepository projetoRepository;
    private final CandidaturaRepository candidaturaRepository;
    private final UsuarioRepository usuarioRepository;

    public ProjetoMembrosService(ProjetoRepository projetoRepository,
                                 CandidaturaRepository candidaturaRepository,
                                 UsuarioRepository usuarioRepository) {
        this.projetoRepository = projetoRepository;
        this.candidaturaRepository = candidaturaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /** Só os IDs, sem carregar usuários: usado nas checagens de acesso do quadro. */
    @Transactional(readOnly = true)
    public Set<Long> idsMembros(Long idProjeto) {
        Projeto projeto = buscarProjeto(idProjeto);
        return idsMembros(idProjeto, projeto);
    }

    @Transactional(readOnly = true)
    public List<MembroProjetoDTO> listar(Long idProjeto) {
        Projeto projeto = buscarProjeto(idProjeto);

        return idsMembros(idProjeto, projeto).stream()
                .map(usuarioRepository::buscarPorId)
                .flatMap(Optional::stream)
                .map(u -> new MembroProjetoDTO(
                        u.getId(), u.getNome(), u.getFotoPerfil(),
                        u.getId().equals(projeto.getIdCriador()),
                        u.ehAdmin()))
                .toList();
    }

    private Projeto buscarProjeto(Long idProjeto) {
        return projetoRepository.buscarPorId(idProjeto)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Projeto não encontrado."));
    }

    private Set<Long> idsMembros(Long idProjeto, Projeto projeto) {
        Set<Long> ids = new LinkedHashSet<>();
        ids.add(projeto.getIdCriador());
        candidaturaRepository.listarPorProjeto(idProjeto).stream()
                .filter(c -> c.getStatusCandidatura() == StatusCandidatura.APROVADA)
                .map(Candidatura::getIdUsuario)
                .forEach(ids::add);
        return ids;
    }
}