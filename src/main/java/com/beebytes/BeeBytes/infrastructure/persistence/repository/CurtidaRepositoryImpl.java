package com.beebytes.BeeBytes.infrastructure.persistence.repository;

import com.beebytes.BeeBytes.domain.model.entity.Curtida;
import com.beebytes.BeeBytes.domain.repository.CurtidaRepository;
import com.beebytes.BeeBytes.infrastructure.persistence.entity.CurtidaEntity;
import com.beebytes.BeeBytes.infrastructure.persistence.springdata.CurtidaSpringDataRepository;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;

@Repository
public class CurtidaRepositoryImpl implements CurtidaRepository {

    private final CurtidaSpringDataRepository springData;

    public CurtidaRepositoryImpl(CurtidaSpringDataRepository springData) {
        this.springData = springData;
    }

    @Override
    public Curtida salvar(Curtida c) {
        return toModel(springData.save(toEntity(c)));
    }

    @Override
    public Optional<Curtida> buscarPorPostagemEUsuario(Long idPostagem, Long idUsuario) {
        return springData.findByIdPostagemAndIdUsuario(idPostagem, idUsuario).map(this::toModel);
    }

    @Override
    public void remover(Long idCurtida) {
        springData.deleteById(idCurtida);
    }

    @Override
    public long contarPorPostagem(Long idPostagem) {
        return springData.countByIdPostagem(idPostagem);
    }

    @Override
    public Map<Long, Long> contarPorPostagens(Collection<Long> ids) {
        if (ids.isEmpty()) return Map.of();
        return springData.contarPorPostagens(ids).stream()
                .collect(Collectors.toMap(row -> (Long) row[0], row -> (Long) row[1]));
    }

    @Override
    public Set<Long> idsCurtidosPeloUsuario(Long idUsuario, Collection<Long> ids) {
        if (ids.isEmpty()) return Set.of();
        return new HashSet<>(springData.idsCurtidosPeloUsuario(idUsuario, ids));
    }

    private CurtidaEntity toEntity(Curtida c) {
        return CurtidaEntity.builder()
                .idCurtida(c.getIdCurtida())
                .idPostagem(c.getIdPostagem())
                .idUsuario(c.getIdUsuario())
                .dataCurtida(c.getDataCurtida())
                .build();
    }

    private Curtida toModel(CurtidaEntity e) {
        return Curtida.builder()
                .idCurtida(e.getIdCurtida())
                .idPostagem(e.getIdPostagem())
                .idUsuario(e.getIdUsuario())
                .dataCurtida(e.getDataCurtida())
                .build();
    }
}
