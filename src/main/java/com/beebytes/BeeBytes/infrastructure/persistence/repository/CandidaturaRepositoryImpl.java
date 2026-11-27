package com.beebytes.BeeBytes.infrastructure.persistence.repository;

import com.beebytes.BeeBytes.domain.model.entity.Candidatura;
import com.beebytes.BeeBytes.domain.model.enums.StatusCandidatura;
import com.beebytes.BeeBytes.domain.repository.CandidaturaRepository;
import com.beebytes.BeeBytes.infrastructure.persistence.entity.CandidaturaEntity;
import com.beebytes.BeeBytes.infrastructure.persistence.springdata.CandidaturaSpringDataRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class CandidaturaRepositoryImpl implements CandidaturaRepository {

    private final CandidaturaSpringDataRepository jpa;

    public CandidaturaRepositoryImpl(CandidaturaSpringDataRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Candidatura salvar(Candidatura c) {
        return toDomain(jpa.save(toEntity(c)));
    }

    @Override
    public Optional<Candidatura> buscarPorId(Long id) {
        return jpa.findById(id).map(this::toDomain);
    }

    @Override
    public long contarPorUsuarioEStatus(Long idUsuario, StatusCandidatura status) {
        return jpa.countByIdUsuarioAndStatus(idUsuario, status);
    }

    @Override
    public boolean existePorUsuarioEProjetoEStatus(Long idUsuario, Long idProjeto, StatusCandidatura status) {
        return jpa.existsByIdUsuarioAndIdProjetoAndStatus(idUsuario, idProjeto, status);
    }

    @Override
    public List<Candidatura> listarPorProjeto(Long idProjeto) {
        return jpa.findByIdProjetoOrderByDataSolicitacaoDesc(idProjeto).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Candidatura> listarPorUsuario(Long idUsuario) {
        return jpa.findByIdUsuarioOrderByDataSolicitacaoDesc(idUsuario).stream().map(this::toDomain).toList();
    }

    private CandidaturaEntity toEntity(Candidatura c) {
        CandidaturaEntity e = new CandidaturaEntity();
        e.setId(c.getIdCandidatura());
        e.setIdUsuario(c.getIdUsuario());
        e.setIdProjeto(c.getIdProjeto());
        e.setMensagem(c.getMensagem());
        e.setStatus(c.getStatusCandidatura());
        e.setDataSolicitacao(c.getDataSolicitacao());
        return e;
    }

    private Candidatura toDomain(CandidaturaEntity e) {
        return new Candidatura(e.getId(), e.getIdUsuario(), e.getIdProjeto(),
                e.getMensagem(), e.getStatus(), e.getDataSolicitacao());
    }

    @Override
    public List<Candidatura> listarPorCriadorEStatus(Long idCriador, StatusCandidatura status) {
        return jpa.listarPorCriadorEStatus(idCriador, status).stream().map(this::toDomain).toList();
    }

}