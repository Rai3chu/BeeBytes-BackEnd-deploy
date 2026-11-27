package com.beebytes.BeeBytes.infrastructure.persistence.repository;

import com.beebytes.BeeBytes.domain.model.entity.Feedback;
import com.beebytes.BeeBytes.domain.repository.FeedbackRepository;
import com.beebytes.BeeBytes.infrastructure.persistence.entity.FeedbackEntity;
import com.beebytes.BeeBytes.infrastructure.persistence.springdata.FeedbackSpringDataRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class FeedbackRepositoryImpl implements FeedbackRepository {

    private final FeedbackSpringDataRepository jpa;

    public FeedbackRepositoryImpl(FeedbackSpringDataRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Feedback salvar(Feedback f) {
        return toDomain(jpa.save(toEntity(f)));
    }

    @Override
    public boolean existe(Long idAvaliador, Long idAvaliado, Long idProjeto) {
        return jpa.existsByIdAvaliadorAndIdAvaliadoAndIdProjeto(idAvaliador, idAvaliado, idProjeto);
    }

    @Override
    public List<Feedback> listarRecebidos(Long idAvaliado) {
        return jpa.findByIdAvaliadoOrderByDataEnvioDesc(idAvaliado)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Feedback> listarEnviadosPorProjeto(Long idAvaliador, Long idProjeto) {
        return jpa.findByIdAvaliadorAndIdProjeto(idAvaliador, idProjeto)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    private FeedbackEntity toEntity(Feedback f) {
        return FeedbackEntity.builder()
                .idFeedback(f.getIdFeedback())
                .idAvaliador(f.getIdAvaliador())
                .idAvaliado(f.getIdAvaliado())
                .idProjeto(f.getIdProjeto())
                .notaTecnica(f.getNotaTecnica())
                .comentario(f.getComentario())
                .dataEnvio(f.getDataEnvio())
                .build();
    }

    private Feedback toDomain(FeedbackEntity e) {
        return Feedback.builder()
                .idFeedback(e.getIdFeedback())
                .idAvaliador(e.getIdAvaliador())
                .idAvaliado(e.getIdAvaliado())
                .idProjeto(e.getIdProjeto())
                .notaTecnica(e.getNotaTecnica())
                .comentario(e.getComentario())
                .dataEnvio(e.getDataEnvio())
                .build();
    }
}