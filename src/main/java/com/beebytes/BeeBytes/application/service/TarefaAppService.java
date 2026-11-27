package com.beebytes.BeeBytes.application.service;

import com.beebytes.BeeBytes.application.dto.request.AdicionarLinkDTO;
import com.beebytes.BeeBytes.application.dto.request.CriarTarefaDTO;
import com.beebytes.BeeBytes.application.dto.request.MoverTarefaDTO;
import com.beebytes.BeeBytes.application.dto.response.TarefaResponseDTO;
import com.beebytes.BeeBytes.application.util.LinkUtil;
import com.beebytes.BeeBytes.domain.model.entity.Tarefa;
import com.beebytes.BeeBytes.domain.model.enums.StatusPr;
import com.beebytes.BeeBytes.domain.model.enums.StatusTarefa;
import com.beebytes.BeeBytes.domain.repository.TarefaRepository;
import com.beebytes.BeeBytes.interfaces.exception.RecursoNaoEncontradoException;
import com.beebytes.BeeBytes.interfaces.exception.RegraNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class TarefaAppService {

    private static final int MAX_LINKS = 10;

    private final TarefaRepository repository;
    private final TarefaAcessoService acesso;
    private final ProjetoAtivoGuard projetoGuard;

    public TarefaAppService(TarefaRepository repository,
                            TarefaAcessoService acesso,
                            ProjetoAtivoGuard projetoGuard) {
        this.repository = repository;
        this.acesso = acesso;
        this.projetoGuard = projetoGuard;
    }

    @Transactional
    public TarefaResponseDTO criar(CriarTarefaDTO dto, String emailUsuario) {
        acesso.exigirLiderDoProjeto(dto.idProjeto(), emailUsuario);
        projetoGuard.exigirAtivo(dto.idProjeto());

        if (dto.titulo() == null || dto.titulo().isBlank()) {
            throw new RegraNegocioException("Informe o título da tarefa.");
        }

        List<Long> responsaveis = dto.idsResponsaveis() == null
                ? List.of()
                : dto.idsResponsaveis().stream().filter(Objects::nonNull).distinct().toList();
        acesso.exigirTodosMembros(dto.idProjeto(), responsaveis);

        List<String> links = dto.links() == null
                ? List.of()
                : dto.links().stream().map(LinkUtil::validar).distinct().toList();
        if (links.size() > MAX_LINKS) {
            throw new RegraNegocioException("Máximo de " + MAX_LINKS + " anexos por tarefa.");
        }

        String linkRepositorio = (dto.linkRepositorio() == null || dto.linkRepositorio().isBlank())
                ? null
                : LinkUtil.validar(dto.linkRepositorio());

        Tarefa tarefa = new Tarefa();
        tarefa.setIdProjeto(dto.idProjeto());
        tarefa.setTitulo(dto.titulo().trim());
        tarefa.setDescricao(dto.descricao() != null ? dto.descricao().trim() : null);
        tarefa.setLinkRepositorio(linkRepositorio);
        tarefa.setLinks(new ArrayList<>(links));
        tarefa.setIdsResponsaveis(new ArrayList<>(responsaveis));
        tarefa.setStatusTarefa(StatusTarefa.A_FAZER);

        return TarefaResponseDTO.de(repository.salvar(tarefa));
    }

    public List<TarefaResponseDTO> listarPorProjeto(Long idProjeto, String emailUsuario) {
        acesso.exigirMembro(idProjeto, emailUsuario);
        return repository.listarPorProjeto(idProjeto).stream()
                .map(TarefaResponseDTO::de)
                .toList();
    }

    @Transactional
    public TarefaResponseDTO mover(Long idTarefa, String emailUsuario, MoverTarefaDTO dto) {
        Tarefa tarefa = repository.buscarPorId(idTarefa)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tarefa não encontrada."));

        projetoGuard.exigirAtivo(tarefa.getIdProjeto());

        StatusTarefa atual = tarefa.getStatusTarefa();
        StatusTarefa destino = dto.status();

        if (atual == destino) {
            return TarefaResponseDTO.de(tarefa);
        }

        if (atual == StatusTarefa.EM_REVISAO) {
            // Só o líder decide: aprova (CONCLUIDO) ou devolve (EM_ANDAMENTO)
            acesso.exigirLider(tarefa, emailUsuario);
            if (destino != StatusTarefa.CONCLUIDO && destino != StatusTarefa.EM_ANDAMENTO) {
                throw new RegraNegocioException(
                        "Uma tarefa em revisão só pode ser aprovada ou devolvida para Em Andamento.");
            }
        } else if (atual == StatusTarefa.CONCLUIDO) {
            throw new RegraNegocioException("Tarefa concluída não pode ser movida.");
        } else {
            acesso.exigirResponsavel(tarefa, emailUsuario);
            if (destino == StatusTarefa.CONCLUIDO) {
                throw new RegraNegocioException(
                        "A tarefa precisa passar por revisão do líder antes de ser concluída.");
            }
        }

        boolean bloqueada = tarefa.getStatusPr() == StatusPr.BLOQUEADA_POR_CONFLITO;
        if (bloqueada && destino == StatusTarefa.EM_REVISAO) {
            throw new RegraNegocioException(
                    "Tarefa bloqueada por conflito no Pull Request. Resolva o conflito antes de avançar.");
        }

        tarefa.setStatusTarefa(destino);
        return TarefaResponseDTO.de(repository.salvar(tarefa));
    }

    @Transactional
    public TarefaResponseDTO adicionarLink(Long idTarefa, String emailUsuario, AdicionarLinkDTO dto) {
        Tarefa tarefa = repository.buscarPorId(idTarefa)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tarefa não encontrada."));

        projetoGuard.exigirAtivo(tarefa.getIdProjeto());
        acesso.exigirResponsavel(tarefa, emailUsuario);

        String url = LinkUtil.validar(dto.url());

        List<String> links = new ArrayList<>(tarefa.getLinks() != null ? tarefa.getLinks() : List.of());
        if (links.contains(url)) {
            throw new RegraNegocioException("Este link já foi anexado.");
        }
        if (links.size() >= MAX_LINKS) {
            throw new RegraNegocioException("Máximo de " + MAX_LINKS + " anexos por tarefa.");
        }

        links.add(url);
        tarefa.setLinks(links);
        return TarefaResponseDTO.de(repository.salvar(tarefa));
    }
}