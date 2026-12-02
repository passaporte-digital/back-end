package br.com.passaportedigital.solicitacao.interno.controller;

import br.com.passaportedigital.atendimento.publico.AtendimentoContract;
import br.com.passaportedigital.shared.config.SwaggerConfig;
import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.publico.enums.Prioridade;
import br.com.passaportedigital.solicitacao.publico.dto.request.RegistrarSolicitacaoRequest;
import br.com.passaportedigital.solicitacao.publico.dto.response.SolicitacaoResponse;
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
import java.util.Map;

@RestController
@RequestMapping("/solicitacoes")
@RequiredArgsConstructor
@Tag(name = "Solicitações", description = "Abertura, acompanhamento e gerenciamento de solicitações de manutenção")
@SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
public class SolicitacoesController {

    private final SolicitacaoService solicitacaoService;
    private final AtendimentoContract atendimentoContract;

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

        return solicitacaoService.toResponse(solicitacao, null);
    }

    @PatchMapping("/{id}/encaminhar")
    @PreAuthorize("hasRole('PROFESSOR')")
    @Operation(summary = "Encaminhar solicitação", description = "Altera a prioridade e define status para EM_MANUTENCAO.")
    public SolicitacaoResponse encaminhar(
            @PathVariable Long id,
            @RequestParam Prioridade prioridade) {

        var solicitacao = solicitacaoService.encaminharSolicitacao(id, prioridade);
        return toResponseComResponsavel(solicitacao);
    }

    @GetMapping
    @PreAuthorize("hasRole('PROFESSOR')")
    @Operation(summary = "Listar todas as solicitações", description = "Retorna todas as solicitações cadastradas.")
    public List<SolicitacaoResponse> listarTodas() {
        return toResponses(solicitacaoService.listarTodas());
    }

    @GetMapping("/minhas")
    @PreAuthorize("hasRole('ALUNO')")
    @Operation(summary = "Listar minhas solicitações", description = "Retorna as solicitações abertas pelo aluno autenticado.")
    public List<SolicitacaoResponse> listarMinhas(
            @AuthenticationPrincipal Jwt jwt) {

        Long solicitanteId = Long.valueOf(jwt.getSubject());
        return toResponses(solicitacaoService.listarPorSolicitante(solicitanteId));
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

        return toResponseComResponsavel(solicitacao);
    }

    private SolicitacaoResponse toResponseComResponsavel(Solicitacao solicitacao) {
        String nomeResponsavel = atendimentoContract
                .findNomeResponsavelMaisRecentePorSolicitacaoId(solicitacao.getId())
                .orElse(null);
        return solicitacaoService.toResponse(solicitacao, nomeResponsavel);
    }

    private List<SolicitacaoResponse> toResponses(List<Solicitacao> solicitacoes) {
        if (solicitacoes.isEmpty()) {
            return List.of();
        }
        List<Long> ids = solicitacoes.stream()
                .map(Solicitacao::getId)
                .toList();
        Map<Long, String> responsaveisPorSolicitacao = atendimentoContract
                .findNomesResponsaveisMaisRecentesPorSolicitacaoIds(ids);

        return solicitacoes.stream()
                .map(s -> solicitacaoService.toResponse(s, responsaveisPorSolicitacao.get(s.getId())))
                .toList();
    }
}
