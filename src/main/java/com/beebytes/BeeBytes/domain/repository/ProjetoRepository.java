package com.beebytes.BeeBytes.domain.repository;

import com.beebytes.BeeBytes.domain.model.entity.Projeto;
import com.beebytes.BeeBytes.infrastructure.persistence.entity.ProjetoEntity;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

public interface ProjetoRepository {

    Optional<Projeto> buscarPorId(Long idProjeto);

    Projeto salvarProjeto(Projeto projeto);

    void excluirProjeto(Long idProjeto);

    Page<Projeto> listar( int page, int size);

    List<Projeto> listarPorUsuario(Long idUsuario);
}
