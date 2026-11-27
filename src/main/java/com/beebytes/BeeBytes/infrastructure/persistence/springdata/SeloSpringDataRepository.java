package com.beebytes.BeeBytes.infrastructure.persistence.springdata;

import com.beebytes.BeeBytes.domain.model.enums.TipoTutorial;
import com.beebytes.BeeBytes.infrastructure.persistence.entity.SeloEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SeloSpringDataRepository extends JpaRepository<SeloEntity, Long> {
    Optional<SeloEntity> findByIdUsuarioAndTipo(Long idUsuario, TipoTutorial tipo);
    List<SeloEntity> findByIdUsuarioOrderByDataConquistaAsc(Long idUsuario);
}
