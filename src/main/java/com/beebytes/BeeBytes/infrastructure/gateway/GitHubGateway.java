package com.beebytes.BeeBytes.infrastructure.gateway;


import com.beebytes.BeeBytes.domain.model.enums.EstadoMerge;
import com.beebytes.BeeBytes.domain.model.valueobject.PullRequestRef;

public interface GitHubGateway {
    EstadoMerge consultarEstadoMerge(PullRequestRef pullRequest);
}
