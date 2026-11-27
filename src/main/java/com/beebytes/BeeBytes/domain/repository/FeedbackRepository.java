package com.beebytes.BeeBytes.domain.repository;

import com.beebytes.BeeBytes.domain.model.entity.Feedback;
import java.util.List;

public interface FeedbackRepository {
    Feedback salvar(Feedback feedback);
    boolean existe(Long idAvaliador, Long idAvaliado, Long idProjeto);
    List<Feedback> listarRecebidos(Long idAvaliado);
    List<Feedback> listarEnviadosPorProjeto(Long idAvaliador, Long idProjeto);
}