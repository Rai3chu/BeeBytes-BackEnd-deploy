package com.beebytes.BeeBytes.interfaces.controller;

import com.beebytes.BeeBytes.application.dto.request.CriarFeedbackDTO;
import com.beebytes.BeeBytes.application.dto.request.MembroAvaliacaoDTO;
import com.beebytes.BeeBytes.application.dto.response.FeedbackResponseDTO;
import com.beebytes.BeeBytes.application.service.FeedbackAppService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/feedbacks")
public class FeedbackController {

    private final FeedbackAppService service;

    public FeedbackController(FeedbackAppService service) { this.service = service; }

    // o líder vem do JWT (auth.getName() = e-mail), nunca do body
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FeedbackResponseDTO criar(@Valid @RequestBody CriarFeedbackDTO dto, Authentication auth) {
        return service.criar(auth.getName(), dto);
    }

    @GetMapping("/recebidos")
    public List<FeedbackResponseDTO> recebidos(Authentication auth) {
        return service.listarRecebidos(auth.getName());
    }

    @GetMapping("/projeto/{idProjeto}/equipe")
    public List<MembroAvaliacaoDTO> equipe(@PathVariable Long idProjeto, Authentication auth) {
        return service.listarEquipeParaAvaliacao(auth.getName(), idProjeto);
    }

    @GetMapping("/projeto/{idProjeto}/enviados")
    public List<FeedbackResponseDTO> enviados(@PathVariable Long idProjeto, Authentication auth) {
        return service.listarEnviadosPorProjeto(auth.getName(), idProjeto);
    }
}