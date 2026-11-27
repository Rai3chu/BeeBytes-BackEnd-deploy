package com.beebytes.BeeBytes.infrastructure.persistence.springdata;

import com.beebytes.BeeBytes.infrastructure.persistence.entity.ComentarioEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Pageable;
import java.util.Collection;
import java.util.List;

public interface ComentarioSpringDataRepository extends JpaRepository<ComentarioEntity, Long> {

    Page<ComentarioEntity> findByIdPostagemOrderByDataComentarioAsc(Long idPostagem, Pageable pageable);

    @Query("""
            select c.idPostagem as idPostagem, count(c) as total
            from ComentarioEntity c
            where c.idPostagem in :ids
            group by c.idPostagem
            """)
    List<ContagemPorPostagem> contarPorPostagens(@Param("ids") Collection<Long> ids);

    interface ContagemPorPostagem {
        Long getIdPostagem();
        Long getTotal();
    }

    long countByIdPostagem(Long idPostagem);

}
