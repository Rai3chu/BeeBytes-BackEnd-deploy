package com.beebytes.BeeBytes.infrastructure.persistence.repository;

import com.beebytes.BeeBytes.domain.model.entity.Projeto;
import com.beebytes.BeeBytes.domain.repository.ProjetoRepository;
import com.beebytes.BeeBytes.infrastructure.persistence.entity.ProjetoEntity;
import com.beebytes.BeeBytes.infrastructure.persistence.entity.UsuarioEntity;
import com.beebytes.BeeBytes.infrastructure.persistence.springdata.ProjetoSpringDataRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ProjetoRepositoryImpl implements ProjetoRepository {

    private final ProjetoSpringDataRepository projetoSpringDataRepository;

    public ProjetoRepositoryImpl(ProjetoSpringDataRepository projetoSpringDataRepository) {
        this.projetoSpringDataRepository = projetoSpringDataRepository;
    }

    @Override
    public Optional<Projeto> buscarPorId(Long id) {
        return projetoSpringDataRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    public Projeto salvarProjeto(Projeto projeto) {
        ProjetoEntity entity = toEntity(projeto);
        ProjetoEntity entitySalva = projetoSpringDataRepository.save(entity);
        return toDomain(entitySalva);
    }

    @Override
    public Page<Projeto> listar(int page, int size) {
        PageRequest pageable = PageRequest.of(page, size);
        return projetoSpringDataRepository.findAll(pageable)
                .map(this::toDomain);
    }

    @Override
    public List<Projeto> listarPorUsuario(Long idUsuario) {
        return projetoSpringDataRepository.buscarPorCriador(idUsuario).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void apagarProjeto(Projeto projeto) {
        if (projeto != null && projeto.getIdProjeto() != null) {
            projetoSpringDataRepository.deleteById(projeto.getIdProjeto());
        }
    }

    private Projeto toDomain(ProjetoEntity entity) {
        if (entity == null) return null;

        return Projeto.builder()
                .idProjeto(entity.getIdProjeto())
                .nomeProjeto(entity.getNomeProjeto())
                .descricao(entity.getDescricao())
                .statusProjeto(entity.getStatusProjeto())
                .idCriador(entity.getCriador() != null ? entity.getCriador().getIdUsuario() : null)
                .tecnologias(entity.getTecnologias())
                .tipoProjeto(entity.getTipoProjeto())
                .dataEncerramento(entity.getDataEncerramento())
                .motivoCancelamento(entity.getMotivoCancelamento())
                .build();
    }

    private ProjetoEntity toEntity(Projeto projeto) {
        if (projeto == null) return null;

        ProjetoEntity entity = new ProjetoEntity();
        entity.setIdProjeto(projeto.getIdProjeto());
        entity.setNomeProjeto(projeto.getNomeProjeto());
        entity.setDescricao(projeto.getDescricao());
        entity.setStatusProjeto(projeto.getStatusProjeto());
        entity.setTecnologias(projeto.getTecnologias());
        entity.setTipoProjeto(projeto.getTipoProjeto());
        entity.setDataEncerramento(projeto.getDataEncerramento());
        entity.setMotivoCancelamento(projeto.getMotivoCancelamento());

        if (projeto.getIdCriador() != null) {
            UsuarioEntity criador = new UsuarioEntity();
            criador.setIdUsuario(projeto.getIdCriador());
            entity.setCriador(criador);
        }

        return entity;
    }
}