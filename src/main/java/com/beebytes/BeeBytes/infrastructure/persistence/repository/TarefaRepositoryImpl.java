package com.beebytes.BeeBytes.infrastructure.persistence.repository;

import com.beebytes.BeeBytes.domain.model.entity.Tarefa;
import com.beebytes.BeeBytes.domain.repository.TarefaRepository;
import com.beebytes.BeeBytes.infrastructure.persistence.entity.TarefaEntity;
import com.beebytes.BeeBytes.infrastructure.persistence.springdata.TarefaSpringDataRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class TarefaRepositoryImpl implements TarefaRepository {

    private final TarefaSpringDataRepository jpa;

    public TarefaRepositoryImpl(TarefaSpringDataRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Tarefa salvar(Tarefa tarefa) {
        return paraDominio(jpa.save(paraEntity(tarefa)));
    }

    @Override
    public Optional<Tarefa> buscarPorId(Long id) {
        return jpa.findById(id).map(this::paraDominio);
    }

    @Override
    public List<Tarefa> listarPorProjeto(Long idProjeto) {
        return jpa.findByIdProjetoOrderByIdAsc(idProjeto).stream().map(this::paraDominio).toList();
    }

    private TarefaEntity paraEntity(Tarefa t) {
        TarefaEntity e = TarefaEntity.novo();
        e.setId(t.getId());
        e.setIdProjeto(t.getIdProjeto());
        e.setTitulo(t.getTitulo());

        // --- Novos campos mapeados para a Entidade ---
        e.setDescricao(t.getDescricao());
        e.setLinkRepositorio(t.getLinkRepositorio());
        e.setLinks(t.getLinks() != null ? new ArrayList<>(t.getLinks()) : new ArrayList<>());
        e.setIdsResponsaveis(t.getIdsResponsaveis() != null ? new ArrayList<>(t.getIdsResponsaveis()) : new ArrayList<>());
        // ---------------------------------------------

        e.setStatusTarefa(t.getStatusTarefa());
        e.setUrlPullRequest(t.getUrlPullRequest());
        e.setStatusPr(t.getStatusPr());

        return e;
    }

    private Tarefa paraDominio(TarefaEntity e) {
        Tarefa t = new Tarefa();
        t.setId(e.getId());
        t.setIdProjeto(e.getIdProjeto());
        t.setTitulo(e.getTitulo());

        // --- Novos campos mapeados para o Domínio ---
        t.setDescricao(e.getDescricao());
        t.setLinkRepositorio(e.getLinkRepositorio());
        t.setLinks(e.getLinks() != null ? new ArrayList<>(e.getLinks()) : new ArrayList<>());
        t.setIdsResponsaveis(e.getIdsResponsaveis() != null ? new ArrayList<>(e.getIdsResponsaveis()) : new ArrayList<>());
        // --------------------------------------------

        t.setStatusTarefa(e.getStatusTarefa());
        t.setUrlPullRequest(e.getUrlPullRequest());
        t.setStatusPr(e.getStatusPr());

        return t;
    }
}