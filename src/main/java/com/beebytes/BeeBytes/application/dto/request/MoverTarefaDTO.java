package com.beebytes.BeeBytes.application.dto.request;


import com.beebytes.BeeBytes.domain.model.enums.StatusTarefa;
import jakarta.validation.constraints.NotNull;

public record MoverTarefaDTO(

        @NotNull
        StatusTarefa status

) {}
