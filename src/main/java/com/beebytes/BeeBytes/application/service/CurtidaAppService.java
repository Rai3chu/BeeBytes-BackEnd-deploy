package com.beebytes.BeeBytes.application.service;

import com.beebytes.BeeBytes.application.dto.response.CurtidaResponseDTO;
import com.beebytes.BeeBytes.domain.model.entity.Curtida;
import com.beebytes.BeeBytes.domain.repository.CurtidaRepository;
import com.beebytes.BeeBytes.domain.repository.PostagemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;


@Service
public class CurtidaAppService {

    private final CurtidaRepository curtidaRepository;
    private final PostagemRepository postagemRepository;

    public CurtidaAppService(CurtidaRepository curtidaRepository,
                             PostagemRepository postagemRepository) {
        this.curtidaRepository = curtidaRepository;
        this.postagemRepository = postagemRepository;
    }

    @Transactional
    public CurtidaResponseDTO alternar(Long idUsuario, Long idPostagem) {
        postagemRepository.buscarPorId(idPostagem)
                .orElseThrow(() -> new IllegalArgumentException("Postagem não encontrada."));

        var existente = curtidaRepository.buscarPorPostagemEUsuario(idPostagem, idUsuario);

        boolean curtiu;
        if (existente.isPresent()) {
            curtidaRepository.remover(existente.get().getIdCurtida());
            curtiu = false;
        } else {
            curtidaRepository.salvar(Curtida.builder()
                    .idPostagem(idPostagem)
                    .idUsuario(idUsuario)
                    .dataCurtida(LocalDateTime.now())
                    .build());
            curtiu = true;
        }

        return new CurtidaResponseDTO(idPostagem, curtiu,
                curtidaRepository.contarPorPostagem(idPostagem));
    }
}