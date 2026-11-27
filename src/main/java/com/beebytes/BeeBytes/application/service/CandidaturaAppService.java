package com.beebytes.BeeBytes.application.service;

import com.beebytes.BeeBytes.application.dto.request.CandidaturaRequest;
import com.beebytes.BeeBytes.application.dto.response.CandidaturaResponse;
import com.beebytes.BeeBytes.domain.model.entity.Candidatura;
import com.beebytes.BeeBytes.domain.model.entity.Projeto;
import com.beebytes.BeeBytes.domain.model.enums.StatusCandidatura;
import com.beebytes.BeeBytes.domain.repository.CandidaturaRepository;
import com.beebytes.BeeBytes.domain.repository.ProjetoRepository;
import com.beebytes.BeeBytes.domain.repository.UsuarioRepository;
import com.beebytes.BeeBytes.interfaces.exception.AcessoNegadoException;
import com.beebytes.BeeBytes.interfaces.exception.RecursoNaoEncontradoException;
import com.beebytes.BeeBytes.interfaces.exception.RegraNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CandidaturaAppService {

    public static final int LIMITE_CANDIDATURAS = 3; // RN01

    private final CandidaturaRepository candidaturaRepository;
    private final ProjetoRepository projetoRepository;
    private final UsuarioRepository usuarioRepository;

    public CandidaturaAppService(CandidaturaRepository candidaturaRepository,
                                 ProjetoRepository projetoRepository,
                                 UsuarioRepository usuarioRepository) {
        this.candidaturaRepository = candidaturaRepository;
        this.projetoRepository = projetoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    //=== Candidatar ================================================================================================//

    @Transactional
    public CandidaturaResponse candidatar(Long idUsuario, CandidaturaRequest request) {
        Projeto projeto = buscarProjeto(request.idProjeto());

        if (projeto.getIdCriador().equals(idUsuario)) {
            throw new RegraNegocioException("O criador não pode se candidatar ao próprio projeto.");
        }

        if (candidaturaRepository.existePorUsuarioEProjetoEStatus(
                idUsuario, projeto.getIdProjeto(), StatusCandidatura.PENDENTE)) {
            throw new RegraNegocioException("Você já possui uma candidatura pendente para este projeto.");
        }

        // RN01
        long numCandidaturas = candidaturaRepository.contarPorUsuarioEStatus(idUsuario, StatusCandidatura.PENDENTE);
        if (numCandidaturas >= LIMITE_CANDIDATURAS) {
            throw new RegraNegocioException(
                    "Limite de " + LIMITE_CANDIDATURAS + " candidaturas pendentes simultâneas atingido.");
        }

        Candidatura nova = Candidatura.builder()
                .idUsuario(idUsuario)
                .idProjeto(projeto.getIdProjeto())
                .mensagem(request.mensagem())
                .statusCandidatura(StatusCandidatura.PENDENTE)
                .dataSolicitacao(LocalDateTime.now())
                .build();

        return paraResponse(candidaturaRepository.salvar(nova));
    }

    //=== Gerenciar =================================================================================================//

    @Transactional
    public CandidaturaResponse aprovar(Long idSolicitante, Long idCandidatura) {
        Candidatura c = buscarCandidatura(idCandidatura);
        exigirCriador(idSolicitante, c.getIdProjeto()); // RN04
        // TODO: adicionar o candidato como membro do projeto (quando o módulo de membros existir)
        return paraResponse(alterarStatus(c, StatusCandidatura.APROVADA));
    }

    @Transactional
    public CandidaturaResponse rejeitar(Long idSolicitante, Long idCandidatura) {
        Candidatura c = buscarCandidatura(idCandidatura);
        exigirCriador(idSolicitante, c.getIdProjeto());
        return paraResponse(alterarStatus(c, StatusCandidatura.REJEITADA));
    }

    @Transactional
    public CandidaturaResponse cancelar(Long idUsuario, Long idCandidatura) {
        Candidatura c = buscarCandidatura(idCandidatura);
        if (!c.getIdUsuario().equals(idUsuario)) {
            throw new AcessoNegadoException("Você só pode cancelar suas próprias candidaturas.");
        }
        return paraResponse(alterarStatus(c, StatusCandidatura.CANCELADA));
    }

    //=== Consultas =================================================================================================//

    @Transactional(readOnly = true)
    public List<CandidaturaResponse> listarPorProjeto(Long idSolicitante, Long idProjeto) {
        exigirCriador(idSolicitante, idProjeto); // RN04
        return candidaturaRepository.listarPorProjeto(idProjeto).stream()
                .map(this::paraResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<CandidaturaResponse> listarMinhas(Long idUsuario) {
        return candidaturaRepository.listarPorUsuario(idUsuario).stream()
                .map(this::paraResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<CandidaturaResponse> listarRecebidasPendentes(Long idCriador) {
        return candidaturaRepository.listarPorCriadorEStatus(idCriador, StatusCandidatura.PENDENTE)
                .stream().map(this::paraResponse).toList();
    }

    //=== Auxiliares ================================================================================================//

    private CandidaturaResponse paraResponse(Candidatura c) {
        String nomeCandidato = usuarioRepository.buscarPorId(c.getIdUsuario())
                .map(u -> u.getNome())
                .orElse("Usuário #" + c.getIdUsuario());
        String tituloProjeto = projetoRepository.buscarPorId(c.getIdProjeto())
                .map(p -> p.getNomeProjeto())
                .orElse("Projeto #" + c.getIdProjeto());
        return CandidaturaResponse.from(c, nomeCandidato, tituloProjeto);
    }

    private Candidatura alterarStatus(Candidatura c, StatusCandidatura novoStatus) {
        if (c.getStatusCandidatura() != StatusCandidatura.PENDENTE) {
            throw new RegraNegocioException("Apenas candidaturas pendentes podem ser alteradas.");
        }
        c.setStatusCandidatura(novoStatus);
        return candidaturaRepository.salvar(c);
    }

    private Projeto buscarProjeto(Long id) {
        return projetoRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Projeto não encontrado."));
    }

    private Candidatura buscarCandidatura(Long id) {
        return candidaturaRepository.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Candidatura não encontrada."));
    }

    private void exigirCriador(Long idSolicitante, Long idProjeto) {
        Projeto projeto = buscarProjeto(idProjeto);
        if (!projeto.getIdCriador().equals(idSolicitante)) {
            throw new AcessoNegadoException("Apenas o criador do projeto pode gerenciar candidaturas.");
        }
    }
}