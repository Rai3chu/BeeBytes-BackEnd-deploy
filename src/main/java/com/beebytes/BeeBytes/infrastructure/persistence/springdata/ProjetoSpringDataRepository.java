package com.beebytes.BeeBytes.infrastructure.persistence.springdata;

import com.beebytes.BeeBytes.infrastructure.persistence.entity.ProjetoEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;


public interface ProjetoSpringDataRepository extends JpaRepository<ProjetoEntity, Long> {


    @Query("SELECT DISTINCT p FROM ProjetoEntity p " +
            "WHERE LOWER(p.nomeProjeto) LIKE LOWER(CONCAT('%', :termo, '%')) " +
            "OR LOWER(p.descricao) LIKE LOWER(CONCAT('%', :termo, '%'))")
    Page<ProjetoEntity> pesquisarPorTermo(@Param("termo") String termo, Pageable pageable);

    @Query("SELECT DISTINCT p FROM ProjetoEntity p WHERE p.criador.idUsuario = :idUsuario")
    List<ProjetoEntity> buscarPorCriador(@Param("idUsuario") Long idUsuario);

}