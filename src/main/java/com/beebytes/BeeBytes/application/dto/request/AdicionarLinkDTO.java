package com.beebytes.BeeBytes.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdicionarLinkDTO(
        @NotBlank(message = "O link é obrigatório.")
        @Size(max = 2048, message = "Link muito longo.")
        String url
) {}
