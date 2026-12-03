package com.beebytes.BeeBytes.infrastructure.persistence.springdata;

import com.beebytes.BeeBytes.infrastructure.persistence.entity.FeedbackEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeedbackSpringDataRepository extends JpaRepository<FeedbackEntity, Long> {
    boolean existsByIdAvaliadorAndIdAvaliadoAndIdProjeto(Long idAvaliador, Long idAvaliado, Long idProjeto);
    List<FeedbackEntity> findByIdAvaliadoOrderByDataEnvioDesc(Long idAvaliado);
    List<FeedbackEntity> findByIdAvaliadorAndIdProjeto(Long idAvaliador, Long idProjeto);

    void deleteByIdProjeto(Long idProjeto);

}
