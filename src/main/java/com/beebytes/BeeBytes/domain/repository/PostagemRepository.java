package com.beebytes.BeeBytes.domain.repository;

import com.beebytes.BeeBytes.domain.model.entity.Candidatura;
import com.beebytes.BeeBytes.domain.model.entity.Postagem;

import java.util.List;
import java.util.Optional;

public interface PostagemRepository {

    Postagem salvar(Postagem postagem);

    List<Postagem> listarRecentes(int pagina, int tamanho);

    boolean existePorId(Long id);

    Optional<Postagem> buscarPorId(Long id);

    void deletarPorId(Long id);
}