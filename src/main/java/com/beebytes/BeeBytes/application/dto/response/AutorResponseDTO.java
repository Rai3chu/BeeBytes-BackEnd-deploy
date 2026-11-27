package com.beebytes.BeeBytes.application.dto.response;

public record AutorResponseDTO(
        Long id,
        String nome,
        String descricao,
        String fotoUrl
   ) {}
