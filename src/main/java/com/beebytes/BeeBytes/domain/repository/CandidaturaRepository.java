package com.beebytes.BeeBytes.domain.repository;

import com.beebytes.BeeBytes.domain.model.entity.Candidatura;
import com.beebytes.BeeBytes.domain.model.enums.StatusCandidatura;
import java.util.List;
import java.util.Optional;

public interface CandidaturaRepository {

    Candidatura salvar(Candidatura candidatura);
    Optional<Candidatura> buscarPorId(Long id);

    long contarPorUsuarioEStatus(Long idUsuario, StatusCandidatura status);

    boolean existePorUsuarioEProjetoEStatus(Long idUsuario, Long idProjeto, StatusCandidatura status);

    List<Candidatura> listarPorProjeto(Long idProjeto);
    List<Candidatura> listarPorUsuario(Long idUsuario);
    List<Candidatura> listarPorCriadorEStatus(Long idCriador, StatusCandidatura status);
}