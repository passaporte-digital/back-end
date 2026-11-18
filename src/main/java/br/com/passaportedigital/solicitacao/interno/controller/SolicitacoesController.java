package br.com.passaportedigital.solicitacao.interno.controller;

import br.com.passaportedigital.shared.config.SwaggerConfig;
import br.com.passaportedigital.solicitacao.publico.PRIORIDADE;
import br.com.passaportedigital.solicitacao.publico.request.RegistrarSolicitacaoRequest;
import br.com.passaportedigital.solicitacao.publico.response.SolicitacaoResponse;
import br.com.passaportedigital.solicitacao.interno.service.SolicitacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/solicitacoes")
@RequiredArgsConstructor
@Tag(name = "Solicitações", description = "Abertura, acompanhamento e gerenciamento de solicitações de manutenção")
@SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
public class SolicitacoesController {

    private final SolicitacaoService solicitacaoService;

    @PostMapping
    @PreAuthorize("hasRole('ALUNO')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar solicitação", description = "Permite ao aluno abrir um chamado de manutenção para uma máquina.")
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

        return solicitacaoService.toResponse(solicitacao);
    }

    @PatchMapping("/{id}/encaminhar")
    @PreAuthorize("hasRole('PROFESSOR')")
    @Operation(summary = "Encaminhar solicitação", description = "Altera a prioridade e define status para EM_MANUTENCAO.")
    public SolicitacaoResponse encaminhar(
            @PathVariable Long id,
            @RequestParam PRIORIDADE prioridade) {

        var solicitacao = solicitacaoService.encaminharSolicitacao(id, prioridade);
        return solicitacaoService.toResponse(solicitacao);
    }

    @GetMapping
    @PreAuthorize("hasRole('PROFESSOR')")
    @Operation(summary = "Listar todas as solicitações", description = "Retorna todas as solicitações cadastradas.")
    public List<SolicitacaoResponse> listarTodas() {
        return solicitacaoService.listarTodas()
                .stream()
                .map(solicitacaoService::toResponse)
                .toList();
    }

    @GetMapping("/minhas")
    @PreAuthorize("hasRole('ALUNO')")
    @Operation(summary = "Listar minhas solicitações", description = "Retorna as solicitações abertas pelo aluno autenticado.")
    public List<SolicitacaoResponse> listarMinhas(
            @AuthenticationPrincipal Jwt jwt) {

        Long solicitanteId = Long.valueOf(jwt.getSubject());

        return solicitacaoService.listarPorSolicitante(solicitanteId)
                .stream()
                .map(solicitacaoService::toResponse)
                .toList();
    }

    @PatchMapping("/{id}/cancelar")
    @PreAuthorize("hasAnyRole('ALUNO', 'PROFESSOR')")
    @Operation(summary = "Cancela uma solicitação", description = "Cancela a solicitação mantendo o histórico de auditoria no banco.")
    public SolicitacaoResponse cancelar(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication) {

        Long usuarioId = Long.valueOf(jwt.getSubject());
        boolean isProfessor = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_PROFESSOR".equals(a.getAuthority()));

        var solicitacao = solicitacaoService.cancelarSolicitacao(id, usuarioId, isProfessor);

        return solicitacaoService.toResponse(solicitacao);
    }
}
