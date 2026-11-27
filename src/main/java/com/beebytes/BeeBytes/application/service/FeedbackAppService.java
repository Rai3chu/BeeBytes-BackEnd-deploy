package com.beebytes.BeeBytes.application.service;

import com.beebytes.BeeBytes.application.dto.request.CriarFeedbackDTO;
import com.beebytes.BeeBytes.application.dto.request.MembroAvaliacaoDTO;
import com.beebytes.BeeBytes.application.dto.response.FeedbackResponseDTO;
import com.beebytes.BeeBytes.domain.model.entity.Feedback;
import com.beebytes.BeeBytes.domain.model.entity.Projeto;
import com.beebytes.BeeBytes.domain.model.entity.Usuario;
import com.beebytes.BeeBytes.domain.model.enums.StatusCandidatura;
import com.beebytes.BeeBytes.domain.model.enums.StatusProjeto;
import com.beebytes.BeeBytes.domain.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class FeedbackAppService {

    private final FeedbackRepository feedbackRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProjetoRepository projetoRepository;
    private final CandidaturaRepository candidaturaRepository;

    public FeedbackAppService(FeedbackRepository feedbackRepository, UsuarioRepository usuarioRepository,
                              ProjetoRepository projetoRepository, CandidaturaRepository candidaturaRepository) {
        this.feedbackRepository = feedbackRepository;
        this.usuarioRepository = usuarioRepository;
        this.projetoRepository = projetoRepository;
        this.candidaturaRepository = candidaturaRepository;
    }

    private Usuario buscarUsuario(String email) {
        return usuarioRepository.buscarPorEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
    }

    private Projeto buscarProjeto(Long idProjeto) {
        return projetoRepository.buscarPorId(idProjeto)
                .orElseThrow(() -> new IllegalArgumentException("Projeto não encontrado."));
    }

    @Transactional
    public FeedbackResponseDTO criar(String emailLider, CriarFeedbackDTO dto) {
        var lider = buscarUsuario(emailLider);
        var projeto = buscarProjeto(dto.idProjeto());

        if (!projeto.getIdCriador().equals(lider.getId()))
            throw new IllegalStateException("Apenas o líder do projeto pode enviar feedback.");

        if (projeto.getStatusProjeto() != StatusProjeto.CONCLUIDO)
            throw new IllegalStateException("O feedback só pode ser enviado após o encerramento do projeto.");

        if (dto.idAvaliado().equals(lider.getId()))
            throw new IllegalArgumentException("Você não pode avaliar a si mesmo.");

        if (!candidaturaRepository.existePorUsuarioEProjetoEStatus(
                dto.idAvaliado(), dto.idProjeto(), StatusCandidatura.APROVADA))
            throw new IllegalArgumentException("O usuário avaliado não participou deste projeto.");

        if (feedbackRepository.existe(lider.getId(), dto.idAvaliado(), dto.idProjeto()))
            throw new IllegalStateException("Você já enviou feedback para este desenvolvedor neste projeto.");

        Feedback salvo = feedbackRepository.salvar(Feedback.builder()
                .idAvaliador(lider.getId())
                .idAvaliado(dto.idAvaliado())
                .idProjeto(dto.idProjeto())
                .notaTecnica(dto.notaTecnica())
                .comentario(dto.comentario().trim())
                .dataEnvio(LocalDateTime.now())
                .build());
        return toDTO(salvo);
    }


    public List<FeedbackResponseDTO> listarRecebidos(String email) {
        var usuario = buscarUsuario(email);
        return feedbackRepository.listarRecebidos(usuario.getId()).stream().map(this::toDTO).toList();
    }


    public List<MembroAvaliacaoDTO> listarEquipeParaAvaliacao(String emailLider, Long idProjeto) {
        var lider = buscarUsuario(emailLider);
        var projeto = buscarProjeto(idProjeto);

        if (!projeto.getIdCriador().equals(lider.getId()))
            throw new IllegalStateException("Apenas o líder do projeto pode acessar esta lista.");

        var avaliados = feedbackRepository.listarEnviadosPorProjeto(lider.getId(), idProjeto)
                .stream().map(Feedback::getIdAvaliado).toList();

        return candidaturaRepository.listarPorProjeto(idProjeto).stream()
                .filter(c -> c.getStatusCandidatura() == StatusCandidatura.APROVADA)
                .map(c -> usuarioRepository.buscarPorId(c.getIdUsuario()))
                .flatMap(Optional::stream)
                .map(u -> new MembroAvaliacaoDTO(u.getId(), u.getNome(), avaliados.contains(u.getId())))
                .toList();
    }

    public List<FeedbackResponseDTO> listarEnviadosPorProjeto(String emailLider, Long idProjeto) {
        var lider = buscarUsuario(emailLider);
        var projeto = buscarProjeto(idProjeto);

        if (!projeto.getIdCriador().equals(lider.getId()))
            throw new IllegalStateException("Apenas o líder do projeto pode acessar estes feedbacks.");

        return feedbackRepository.listarEnviadosPorProjeto(lider.getId(), idProjeto)
                .stream().map(this::toDTO).toList();
    }

    private FeedbackResponseDTO toDTO(Feedback f) {
        return new FeedbackResponseDTO(f.getIdFeedback(), f.getIdProjeto(), f.getIdAvaliador(),
                f.getIdAvaliado(), f.getNotaTecnica(), f.getComentario(), f.getDataEnvio());
    }
}
