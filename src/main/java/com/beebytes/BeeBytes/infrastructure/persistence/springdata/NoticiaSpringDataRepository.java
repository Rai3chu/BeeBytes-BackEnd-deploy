package com.beebytes.BeeBytes.infrastructure.persistence.springdata;

import com.beebytes.BeeBytes.infrastructure.persistence.entity.NoticiaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NoticiaSpringDataRepository extends JpaRepository<NoticiaEntity, Long> {
    List<NoticiaEntity> findAllByOrderByDataPostagemDesc();
}
