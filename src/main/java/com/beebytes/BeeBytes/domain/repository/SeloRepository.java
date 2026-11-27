package com.beebytes.BeeBytes.domain.repository;

import com.beebytes.BeeBytes.domain.model.entity.Selo;
import com.beebytes.BeeBytes.domain.model.enums.TipoTutorial;

import java.util.List;
import java.util.Optional;

public interface SeloRepository {
    Selo salvar(Selo selo);
    Optional<Selo> buscarPorUsuarioETipo(Long idUsuario, TipoTutorial tipo);
    List<Selo> listarPorUsuario(Long idUsuario);
}
