package com.beebytes.BeeBytes.infrastructure.persistence.repository;

import com.beebytes.BeeBytes.domain.model.entity.Selo;
import com.beebytes.BeeBytes.domain.model.enums.TipoTutorial;
import com.beebytes.BeeBytes.domain.repository.SeloRepository;
import com.beebytes.BeeBytes.infrastructure.persistence.entity.SeloEntity;
import com.beebytes.BeeBytes.infrastructure.persistence.springdata.SeloSpringDataRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class SeloRepositoryImpl implements SeloRepository {

    private final SeloSpringDataRepository jpa;

    public SeloRepositoryImpl(SeloSpringDataRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Selo salvar(Selo s) {
        return paraDominio(jpa.save(paraEntity(s)));
    }

    @Override
    public Optional<Selo> buscarPorUsuarioETipo(Long idUsuario, TipoTutorial tipo) {
        return jpa.findByIdUsuarioAndTipo(idUsuario, tipo).map(this::paraDominio);
    }

    @Override
    public List<Selo> listarPorUsuario(Long idUsuario) {
        return jpa.findByIdUsuarioOrderByDataConquistaAsc(idUsuario).stream()
                .map(this::paraDominio)
                .toList();
    }

    private SeloEntity paraEntity(Selo s) {
        return SeloEntity.builder()
                .idSelo(s.getId())
                .idUsuario(s.getIdUsuario())
                .tipo(s.getTipo())
                .stack(s.getStack())
                .fixado(s.isFixado())
                .dataConquista(s.getDataConquista())
                .build();
    }

    private Selo paraDominio(SeloEntity e) {
        return new Selo(e.getIdSelo(), e.getIdUsuario(), e.getTipo(), e.getStack(), e.getDataConquista(), e.isFixado());
    }
}
