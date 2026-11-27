package com.beebytes.BeeBytes.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VincularPullRequestDTO(

        @NotBlank @Size(max = 255)
        String url

) {}
