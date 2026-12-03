package com.beebytes.BeeBytes.infrastructure.persistence.springdata;

import com.beebytes.BeeBytes.domain.model.enums.StatusCandidatura;
import com.beebytes.BeeBytes.infrastructure.persistence.entity.CandidaturaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CandidaturaSpringDataRepository extends JpaRepository<CandidaturaEntity, Long> {

    long countByIdUsuarioAndStatus(Long idUsuario, StatusCandidatura status);

    boolean existsByIdUsuarioAndIdProjetoAndStatus(Long idUsuario, Long idProjeto, StatusCandidatura status);
    List<CandidaturaEntity> findByIdProjetoOrderByDataSolicitacaoDesc(Long idProjeto);
    List<CandidaturaEntity> findByIdUsuarioOrderByDataSolicitacaoDesc(Long idUsuario);
    @Query("""
    SELECT c FROM CandidaturaEntity c
    WHERE c.status = :status
      AND c.idProjeto IN (SELECT p.id FROM ProjetoEntity p WHERE p.criador.id = :idCriador)
    ORDER BY c.dataSolicitacao DESC
""")
    List<CandidaturaEntity> listarPorCriadorEStatus(@Param("idCriador") Long idCriador,
                                                    @Param("status") StatusCandidatura status);

    void deleteByIdProjeto(Long idProjeto);
}
