package com.beebytes.BeeBytes.infrastructure.persistence.entity;

import com.beebytes.BeeBytes.domain.model.enums.StackTutorial;
import com.beebytes.BeeBytes.domain.model.enums.TipoTutorial;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "selos",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_selo_usuario_tipo",
                columnNames = {"id_usuario", "tipo"})
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeloEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_selo")
    private Long idSelo;

    @Column(name = "id_usuario", nullable = false)
    private Long idUsuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 20)
    private TipoTutorial tipo;

    @Enumerated(EnumType.STRING)
    @Column(name = "stack", nullable = false, length = 20)
    private StackTutorial stack;

    @Column(name = "fixado", nullable = false)
    private boolean fixado;

    @Column(name = "data_conquista", nullable = false)
    private LocalDateTime dataConquista;
}
