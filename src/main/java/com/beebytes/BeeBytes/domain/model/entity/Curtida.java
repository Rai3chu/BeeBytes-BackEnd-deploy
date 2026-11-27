package com.beebytes.BeeBytes.domain.model.entity;

import lombok.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Curtida {
    private Long idCurtida;
    private Long idPostagem;
    private Long idUsuario;
    private LocalDateTime dataCurtida;
}
