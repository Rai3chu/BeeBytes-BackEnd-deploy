package com.beebytes.BeeBytes.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CriarTarefaDTO(
        @NotNull
        Long idProjeto,

        @NotBlank @Size(max = 150)
        String titulo,

        @Size(max = 1000)
        String descricao,

        List<Long> idsResponsaveis,

        String linkRepositorio,

        List<String> links
) {
}
