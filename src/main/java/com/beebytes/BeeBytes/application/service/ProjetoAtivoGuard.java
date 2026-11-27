package com.beebytes.BeeBytes.application.service;

import com.beebytes.BeeBytes.domain.model.entity.Projeto;
import com.beebytes.BeeBytes.domain.repository.ProjetoRepository;
import com.beebytes.BeeBytes.interfaces.exception.RecursoNaoEncontradoException;
import com.beebytes.BeeBytes.interfaces.exception.RegraNegocioException;
import org.springframework.stereotype.Component;

/** Barra alterações em projetos concluídos ou cancelados. */
@Component
public class ProjetoAtivoGuard {

    private final ProjetoRepository projetoRepository;

    public ProjetoAtivoGuard(ProjetoRepository projetoRepository) {
        this.projetoRepository = projetoRepository;
    }

    public void exigirAtivo(Long idProjeto) {
        Projeto projeto = projetoRepository.buscarPorId(idProjeto)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Projeto não encontrado."));
        if (projeto.estaEncerrado()) {
            throw new RegraNegocioException("Projeto encerrado: o quadro é somente leitura.");
        }
    }
}