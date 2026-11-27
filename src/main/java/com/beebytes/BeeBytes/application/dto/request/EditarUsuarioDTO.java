package com.beebytes.BeeBytes.application.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EditarUsuarioDTO {
    String nome;
    String email;
    String descricao;
    String linkGithub;
}
