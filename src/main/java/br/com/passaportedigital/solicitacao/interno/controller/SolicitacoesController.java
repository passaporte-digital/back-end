package br.com.passaportedigital.solicitacao.interno.controller;

import br.com.passaportedigital.shared.config.SwaggerConfig;
import br.com.passaportedigital.solicitacao.publico.RegistrarSolicitacaoRequest;
import br.com.passaportedigital.solicitacao.publico.SolicitacaoResponse;
import br.com.passaportedigital.solicitacao.interno.service.SolicitacaoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/solicitacoes")
@RequiredArgsConstructor
@SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
public class SolicitacoesController {

    private final SolicitacaoService solicitacaoService;

    @PostMapping
    @PreAuthorize("hasRole('ALUNO')")
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitacaoResponse registrar(
            @Valid @RequestBody RegistrarSolicitacaoRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        Long solicitanteId = Long.valueOf(jwt.getSubject());

        var solicitacao = solicitacaoService.registrar(
                solicitanteId,
                request.maquinaId(),
                request.tipo(),
                request.descricao(),
                request.prioridade()
        );

        return SolicitacaoResponse.from(solicitacao);
    }

    @PatchMapping("/{id}/encaminhar")
    @PreAuthorize("hasRole('PROFESSOR')")
    public SolicitacaoResponse encaminhar(
            @PathVariable Long id,
            @RequestParam String prioridade) {

        var solicitacao = solicitacaoService.encaminhar(id, prioridade);

        return SolicitacaoResponse.from(solicitacao);
    }

    @GetMapping
<<<<<<< Updated upstream
    public List<SolicitacaoResponse> listarTodas(){
=======
    @PreAuthorize("hasRole('PROFESSOR')")
    public List<SolicitacaoResponse> listarTodas() {
>>>>>>> Stashed changes
        return solicitacaoService.listarTodas()
                .stream()
                .map(SolicitacaoResponse::from)
                .toList();
    }

    @GetMapping("/minhas")
    @PreAuthorize("hasRole('ALUNO')")
    public List<SolicitacaoResponse> listarMinhas(
            @AuthenticationPrincipal Jwt jwt) {

        Long solicitanteId = Long.valueOf(jwt.getSubject());

        return solicitacaoService.listarPorSolicitante(solicitanteId)
                .stream()
                .map(SolicitacaoResponse::from)
                .toList();
    }
}
