package com.beebytes.BeeBytes.application.dto.response;

import com.beebytes.BeeBytes.domain.model.enums.StatusProjeto;
import com.beebytes.BeeBytes.domain.model.enums.Tecnologias;
import com.beebytes.BeeBytes.domain.model.enums.TipoProjeto;

import java.util.List;

public record ProjetoEnumResponse(
        List<TipoProjeto> tipos,
        List<Tecnologias> tecnologias,
        List<StatusProjeto> status
) {}