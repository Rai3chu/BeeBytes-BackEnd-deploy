package com.beebytes.BeeBytes.domain.repository;

import com.beebytes.BeeBytes.domain.model.entity.Curtida;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public interface CurtidaRepository {

    Curtida salvar(Curtida curtida);

    Optional<Curtida> buscarPorPostagemEUsuario(Long idPostagem, Long idUsuario);

    void remover(Long idCurtida);

    long contarPorPostagem(Long idPostagem);

    Map<Long, Long> contarPorPostagens(Collection<Long> idsPostagens);

    Set<Long> idsCurtidosPeloUsuario(Long idUsuario, Collection<Long> idsPostagens);
}