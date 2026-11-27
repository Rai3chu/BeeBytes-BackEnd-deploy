package com.beebytes.BeeBytes.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "curtidas",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_postagem", "id_usuario"}))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CurtidaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_curtida")
    private Long idCurtida;

    @Column(name = "id_postagem", nullable = false)
    private Long idPostagem;

    @Column(name = "id_usuario", nullable = false)
    private Long idUsuario;

    @Column(name = "data_curtida", nullable = false)
    private LocalDateTime dataCurtida;
}
