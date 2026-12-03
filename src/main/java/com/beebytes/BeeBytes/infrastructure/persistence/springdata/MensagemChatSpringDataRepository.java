package com.beebytes.BeeBytes.infrastructure.persistence.springdata;

import com.beebytes.BeeBytes.infrastructure.persistence.entity.MensagemChatEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MensagemChatSpringDataRepository extends JpaRepository<MensagemChatEntity, Long> {

    List<MensagemChatEntity> findByIdProjetoOrderByDataEnvioAsc(Long idProjeto);

    void deleteByIdProjeto(Long idProjeto);

}
