package com.beebytes.BeeBytes.infrastructure.persistence.springdata;

import com.beebytes.BeeBytes.infrastructure.persistence.entity.TarefaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TarefaSpringDataRepository extends JpaRepository<TarefaEntity, Long> {
    List<TarefaEntity> findByIdProjetoOrderByIdAsc(Long idProjeto);
    void deleteByIdProjeto(Long idProjeto);
}
