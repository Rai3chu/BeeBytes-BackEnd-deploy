package com.beebytes.BeeBytes.infrastructure.persistence.repository;

import com.beebytes.BeeBytes.domain.model.entity.Postagem;
import com.beebytes.BeeBytes.domain.repository.PostagemRepository;
import com.beebytes.BeeBytes.infrastructure.persistence.entity.PostagemEntity;
import com.beebytes.BeeBytes.infrastructure.persistence.springdata.PostagemSpringDataRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PostagemRepositoryImpl implements PostagemRepository {

    private final PostagemSpringDataRepository springData;

    public PostagemRepositoryImpl(PostagemSpringDataRepository springData) {
        this.springData = springData;
    }

    @Override
    public Postagem salvar(Postagem postagem) {
        PostagemEntity salva = springData.save(paraEntity(postagem));
        return paraDominio(salva);
    }

    @Override
    public List<Postagem> listarRecentes(int pagina, int tamanho) {
        return springData
                .findAllByOrderByDataCriacaoDesc(PageRequest.of(pagina, tamanho))
                .map(this::paraDominio)
                .getContent();
    }

    @Override
    public boolean existePorId(Long id) {
        return springData.existsById(id);
    }

    @Override
    public Optional<Postagem> buscarPorId(Long id) {
        return springData.findById(id)
                .map(this::paraDominio);
    }

    @Override
    public void deletarPorId(Long id) {
        springData.deleteById(id);
    }

    private PostagemEntity paraEntity(Postagem p) {
        return new PostagemEntity(p.getId(), p.getIdUsuario(), p.getConteudo(),
                p.getDataCriacao(), p.getImagemUrl());
    }

    private Postagem paraDominio(PostagemEntity e) {
        return new Postagem(e.getId(), e.getIdUsuario(), e.getConteudo(),
                e.getDataCriacao(), e.getImagemUrl());
    }
}