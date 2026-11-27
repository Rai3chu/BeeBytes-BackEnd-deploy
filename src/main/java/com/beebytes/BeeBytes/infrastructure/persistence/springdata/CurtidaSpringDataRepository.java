package com.beebytes.BeeBytes.infrastructure.persistence.springdata;

import com.beebytes.BeeBytes.infrastructure.persistence.entity.CurtidaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CurtidaSpringDataRepository extends JpaRepository<CurtidaEntity, Long> {

    Optional<CurtidaEntity> findByIdPostagemAndIdUsuario(Long idPostagem, Long idUsuario);

    long countByIdPostagem(Long idPostagem);

    @Query("select c.idPostagem, count(c) from CurtidaEntity c " +
            "where c.idPostagem in :ids group by c.idPostagem")
    List<Object[]> contarPorPostagens(@Param("ids") Collection<Long> ids);

    @Query("select c.idPostagem from CurtidaEntity c " +
            "where c.idUsuario = :idUsuario and c.idPostagem in :ids")
    List<Long> idsCurtidosPeloUsuario(@Param("idUsuario") Long idUsuario,
                                      @Param("ids") Collection<Long> ids);
}
