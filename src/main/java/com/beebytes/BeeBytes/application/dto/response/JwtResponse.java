package com.beebytes.BeeBytes.application.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class JwtResponse {
    private String token;
    private Long id;
    private String nome;
    private String email;
    private String tipoUsuario;
    private String fotoPerfil;
    private String linkGithub;
}