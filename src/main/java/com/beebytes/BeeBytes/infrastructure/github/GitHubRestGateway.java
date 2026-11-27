package com.beebytes.BeeBytes.infrastructure.github;

import com.beebytes.BeeBytes.domain.model.enums.EstadoMerge;
import com.beebytes.BeeBytes.domain.model.valueobject.PullRequestRef;
import com.beebytes.BeeBytes.infrastructure.gateway.GitHubGateway;
import com.beebytes.BeeBytes.interfaces.exception.GitHubIndisponivelException;
import com.beebytes.BeeBytes.interfaces.exception.RecursoNaoEncontradoException;
import com.beebytes.BeeBytes.interfaces.exception.RegraNegocioException;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/* consome GET /repos/{owner}/{repo}/pulls/{number} da API REST oficial do GitHub. */
@Component
public class GitHubRestGateway implements GitHubGateway {

    private static final long ESPERA_RETENTATIVA_MS = 1500;

    private final RestClient client;

    public GitHubRestGateway(RestClient.Builder builder,
                             @Value("${github.api.base-url:https://api.github.com}") String baseUrl,
                             @Value("${github.api.token:}") String token) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(5000);

        builder.baseUrl(baseUrl)
                .requestFactory(factory)
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .defaultHeader("X-GitHub-Api-Version", "2022-11-28");
        if (token != null && !token.isBlank()) {
            builder.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
        this.client = builder.build();
    }

    @Override
    public EstadoMerge consultarEstadoMerge(PullRequestRef ref) {
        EstadoMerge estado = consultar(ref);
        if (estado == EstadoMerge.INDETERMINADO) {
            // O GitHub calcula "mergeable" de forma assíncrona: na primeira consulta costuma vir null.
            aguardar();
            estado = consultar(ref);
        }
        return estado;
    }

    private EstadoMerge consultar(PullRequestRef ref) {
        try {
            JsonNode pr = client.get()
                    .uri("/repos/{owner}/{repo}/pulls/{numero}", ref.owner(), ref.repositorio(), ref.numero())
                    .retrieve()
                    .body(JsonNode.class);
            return interpretar(pr);
        } catch (HttpClientErrorException.NotFound e) {
            throw new RecursoNaoEncontradoException(
                    "Pull Request não encontrado. Confira a URL e se o repositório é acessível.");
        } catch (HttpClientErrorException.Unauthorized e) {
            throw new GitHubIndisponivelException(
                    "O token de acesso ao GitHub configurado no servidor é inválido ou expirou. "
                            + "Avise o administrador.", e);
        } catch (RestClientResponseException e) {
            int status = e.getStatusCode().value();
            if (status == 403 || status == 429) {
                throw new GitHubIndisponivelException(
                        "Limite de consultas ao GitHub atingido. Tente novamente em alguns minutos.", e);
            }
            throw new GitHubIndisponivelException(
                    "Não foi possível consultar o GitHub agora (HTTP " + status
                            + "). Tente novamente em instantes.", e);
        } catch (ResourceAccessException e) {
            throw new GitHubIndisponivelException(
                    "Não foi possível conectar ao GitHub. Tente novamente em instantes.", e);
        }
    }

    private void aguardar() {
        try {
            Thread.sleep(ESPERA_RETENTATIVA_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static EstadoMerge interpretar(JsonNode pr) {
        if (pr == null) {
            return EstadoMerge.INDETERMINADO;
        }
        if (pr.path("merged").asBoolean(false)) {
            return EstadoMerge.INTEGRAVEL;
        }
        if ("closed".equals(pr.path("state").asText())) {
            throw new RegraNegocioException("Este Pull Request foi fechado sem ser mesclado.");
        }
        JsonNode mergeable = pr.path("mergeable");
        if (mergeable.isMissingNode() || mergeable.isNull()) {
            return EstadoMerge.INDETERMINADO;
        }
        return mergeable.asBoolean() ? EstadoMerge.INTEGRAVEL : EstadoMerge.CONFLITO;
    }
}