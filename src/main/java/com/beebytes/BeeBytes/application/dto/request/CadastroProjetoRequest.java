package com.beebytes.BeeBytes.application.dto.request;

import com.beebytes.BeeBytes.domain.model.enums.StatusProjeto;
import com.beebytes.BeeBytes.domain.model.enums.Tecnologias;
import com.beebytes.BeeBytes.domain.model.enums.TipoProjeto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class CadastroProjetoRequest {

    @NotBlank(message = "O nome do projeto é obrigatório.")
    private String nomeProjeto;

    @NotBlank(message = "A descrição é obrigatória.")
    private String descricao;

    @NotNull(message = "O ID do criador é obrigatório.")
    private Long idCriador;

    // ALTERE AQUI: De @NotEmpty para @NotNull
    @NotNull(message = "O tipo do projeto é obrigatório.")
    private TipoProjeto tipoProjeto;

    // Listas continuam usando @NotEmpty
    @NotEmpty(message = "Selecione pelo menos uma tecnologia.")
    private List<Tecnologias> tecnologias;

    private StatusProjeto statusProjeto;


}