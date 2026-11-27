package com.beebytes.BeeBytes.domain.model.entity;

import com.beebytes.BeeBytes.domain.model.enums.StackTutorial;
import com.beebytes.BeeBytes.domain.model.enums.TipoTutorial;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

/** Model de domínio: só carrega dados, sem regra e sem JPA. Um selo por usuário e por tipo de tutorial. */
@Getter
@AllArgsConstructor
public class Selo {
    private final Long id;
    private final Long idUsuario;
    private final TipoTutorial tipo;
    private final StackTutorial stack;
    private final LocalDateTime dataConquista;
    private final boolean fixado;
}
