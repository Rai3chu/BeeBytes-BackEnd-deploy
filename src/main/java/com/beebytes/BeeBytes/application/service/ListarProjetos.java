package com.beebytes.BeeBytes.application.service;

import com.beebytes.BeeBytes.application.dto.response.ProjetoDTO;
import com.beebytes.BeeBytes.domain.model.entity.Projeto;
import com.beebytes.BeeBytes.domain.model.enums.Tecnologias;
import com.beebytes.BeeBytes.domain.model.enums.TipoProjeto;
import com.beebytes.BeeBytes.domain.repository.ProjetoRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListarProjetos {

    private final ProjetoRepository projetoRepository;

    public ListarProjetos(ProjetoRepository projetoRepository) {
        this.projetoRepository = projetoRepository;
    }

    public Page<ProjetoDTO> executar(int page, int size) {
        Page<Projeto> paginaProjetos = projetoRepository.listar(page, size);

        return paginaProjetos.map(projeto -> new ProjetoDTO(
                projeto.getIdProjeto(),
                projeto.getIdCriador(),
                projeto.getNomeProjeto(),
                projeto.getDescricao(),
                projeto.getStatusProjeto(),
                projeto.getTecnologias().stream()
                        .map(Tecnologias::name)
                        .toList(),
                List.of(projeto.getTipoProjeto().name())
        ));
    }
}