package com.beebytes.BeeBytes.application.service;

import com.beebytes.BeeBytes.application.dto.request.VincularPullRequestDTO;
import com.beebytes.BeeBytes.application.dto.response.TarefaResponseDTO;
import com.beebytes.BeeBytes.application.util.PullRequestUrlParser;
import com.beebytes.BeeBytes.domain.model.entity.Tarefa;
import com.beebytes.BeeBytes.domain.model.enums.EstadoMerge;
import com.beebytes.BeeBytes.domain.model.enums.StatusPr;
import com.beebytes.BeeBytes.domain.model.enums.StatusTarefa;
import com.beebytes.BeeBytes.domain.model.valueobject.PullRequestRef;
import com.beebytes.BeeBytes.domain.repository.TarefaRepository;
import com.beebytes.BeeBytes.infrastructure.gateway.GitHubGateway;
import com.beebytes.BeeBytes.interfaces.exception.RecursoNaoEncontradoException;
import com.beebytes.BeeBytes.interfaces.exception.RegraNegocioException;
import org.springframework.stereotype.Service;

// Sem @Transactional de propósito: não segura conexão do banco durante a chamada HTTP ao GitHub.
@Service
public class IntegracaoPullRequestAppService {

    private final TarefaRepository repository;
    private final GitHubGateway gitHub;
    private final TarefaAcessoService acesso;
    private final ProjetoAtivoGuard projetoGuard;

    public IntegracaoPullRequestAppService(TarefaRepository repository, GitHubGateway gitHub,
                                           TarefaAcessoService acesso,
                                           ProjetoAtivoGuard projetoGuard) {
        this.repository = repository;
        this.gitHub = gitHub;
        this.acesso = acesso;
        this.projetoGuard = projetoGuard;
    }

    /** RF13/RF14: só o responsável vincula, com a tarefa em "Em Andamento". */
    public TarefaResponseDTO vincular(Long idTarefa, String emailUsuario, VincularPullRequestDTO dto) {
        Tarefa tarefa = buscar(idTarefa);
        projetoGuard.exigirAtivo(tarefa.getIdProjeto());
        acesso.exigirResponsavel(tarefa, emailUsuario);

        PullRequestRef ref = PullRequestUrlParser.extrair(dto.url());

        if (!PullRequestUrlParser.pertenceAoRepositorio(tarefa.getLinkRepositorio(), ref)) {
            throw new RegraNegocioException(
                    "O Pull Request precisa ser do repositório vinculado à tarefa: " + tarefa.getLinkRepositorio());
        }
        if (tarefa.getStatusTarefa() != StatusTarefa.EM_ANDAMENTO) {
            throw new RegraNegocioException(
                    "O Pull Request só pode ser vinculado quando a tarefa está em 'Em Andamento'.");
        }

        EstadoMerge estado = gitHub.consultarEstadoMerge(ref);

        tarefa.setUrlPullRequest(PullRequestUrlParser.canonica(ref));
        aplicarEstadoMerge(tarefa, estado);
        return TarefaResponseDTO.de(repository.salvar(tarefa));
    }

    /** RF17: o responsável ou o líder (que pode reconferir antes de aprovar) reconsultam o GitHub. */
    public TarefaResponseDTO verificar(Long idTarefa, String emailUsuario) {
        Tarefa tarefa = buscar(idTarefa);
        projetoGuard.exigirAtivo(tarefa.getIdProjeto());
        acesso.exigirResponsavelOuLider(tarefa, emailUsuario);
        exigirVerificavel(tarefa);

        PullRequestRef ref = PullRequestUrlParser.extrair(tarefa.getUrlPullRequest());
        EstadoMerge estado = gitHub.consultarEstadoMerge(ref);

        aplicarEstadoMerge(tarefa, estado);
        return TarefaResponseDTO.de(repository.salvar(tarefa));
    }

    /** RF18: o estado do GitHub decide a coluna e o status do PR. */
    private void aplicarEstadoMerge(Tarefa tarefa, EstadoMerge estado) {
        exigirVerificavel(tarefa);
        switch (estado) {
            case INTEGRAVEL -> {
                tarefa.setStatusPr(StatusPr.LIMPO);
                if (tarefa.getStatusTarefa() == StatusTarefa.EM_ANDAMENTO) {
                    tarefa.setStatusTarefa(StatusTarefa.EM_REVISAO);
                }
            }
            case CONFLITO -> {
                tarefa.setStatusPr(StatusPr.BLOQUEADA_POR_CONFLITO);
                if (tarefa.getStatusTarefa() == StatusTarefa.EM_REVISAO) {
                    tarefa.setStatusTarefa(StatusTarefa.EM_ANDAMENTO);
                }
            }
            case INDETERMINADO -> tarefa.setStatusPr(StatusPr.PENDENTE_VERIFICACAO);
        }
    }

    private void exigirVerificavel(Tarefa tarefa) {
        if (tarefa.getUrlPullRequest() == null) {
            throw new RegraNegocioException("A tarefa não possui Pull Request vinculado.");
        }
        StatusTarefa coluna = tarefa.getStatusTarefa();
        if (coluna != StatusTarefa.EM_ANDAMENTO && coluna != StatusTarefa.EM_REVISAO) {
            throw new RegraNegocioException(
                    "O Pull Request só é verificado enquanto a tarefa está em 'Em Andamento' ou 'Em Revisão'.");
        }
    }

    private Tarefa buscar(Long idTarefa) {
        return repository.buscarPorId(idTarefa)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tarefa não encontrada."));
    }
}