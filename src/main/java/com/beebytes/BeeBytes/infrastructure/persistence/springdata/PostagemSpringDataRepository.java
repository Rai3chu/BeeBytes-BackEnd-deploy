package com.beebytes.BeeBytes.infrastructure.persistence.springdata;

import com.beebytes.BeeBytes.infrastructure.persistence.entity.PostagemEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostagemSpringDataRepository extends JpaRepository<PostagemEntity, Long> {

    Page<PostagemEntity> findAllByOrderByDataCriacaoDesc(Pageable pageable);
}
