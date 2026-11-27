package com.beebytes.BeeBytes.application.dto.response;

import com.beebytes.BeeBytes.domain.model.entity.Tarefa;
import com.beebytes.BeeBytes.domain.model.enums.StatusPr;
import com.beebytes.BeeBytes.domain.model.enums.StatusTarefa;

import java.util.List;

public record TarefaResponseDTO(
        Long id,
        Long idProjeto,
        String titulo,
        String descricao,
        List<Long> idsResponsaveis,
        String linkRepositorio,
        List<String> links,
        StatusTarefa statusTarefa,
        String urlPullRequest,
        StatusPr statusPr,
        List<String> instrucoesResolucao) {

    private static final List<String> INSTRUCOES_CONFLITO = List.of(
            "Seu Pull Request tem conflito com a branch de destino e não pode ser integrado.",
            "1. Atualize as referências remotas: git fetch origin",
            "2. Vá para a sua branch: git checkout <sua-branch>",
            "3. Traga as mudanças da branch de destino: git merge origin/<branch-de-destino>",
            "4. Abra os arquivos marcados com <<<<<<<, ======= e >>>>>>> e escolha o código correto.",
            "5. Marque os arquivos que você resolveu e registre: git add <arquivos-resolvidos> && git commit",
            "6. Envie para o GitHub: git push origin <sua-branch>",
            "7. Volte aqui e clique em 'Verificar Novamente'.");

    public static TarefaResponseDTO de(Tarefa t) {
        List<String> instrucoes = t.getStatusPr() == StatusPr.BLOQUEADA_POR_CONFLITO
                ? INSTRUCOES_CONFLITO
                : List.of();

        return new TarefaResponseDTO(
                t.getId(),
                t.getIdProjeto(),
                t.getTitulo(),

                t.getDescricao(),
                t.getIdsResponsaveis(),
                t.getLinkRepositorio(),
                t.getLinks(),

                t.getStatusTarefa(),
                t.getUrlPullRequest(),
                t.getStatusPr(),
                instrucoes
        );
    }
}