package br.com.passaportedigital.atendimento.interno.controller;

import br.com.passaportedigital.atendimento.interno.service.AtendimentoService;
import br.com.passaportedigital.atendimento.publico.dto.request.AtendimentoRequest;
import br.com.passaportedigital.atendimento.publico.dto.request.EncaminharSolicitacaoRequest;
import br.com.passaportedigital.atendimento.publico.dto.response.AtendimentoResponse;
import br.com.passaportedigital.shared.config.SwaggerConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/atendimentos")
@RequiredArgsConstructor
@Validated
@Tag(name = "Atendimentos", description = "Cadastro e gerenciamento de atendimentos de manutenção")
@SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
public class AtendimentoController {

    private final AtendimentoService atendimentoService;

    @PostMapping("/encaminhar")
    @PreAuthorize("hasRole('PROFESSOR')")
    @Operation(summary = "Encaminhar solicitação", description = "Registra ou atualiza prioridade, categoria técnica e responsável de um atendimento em andamento.")
    @ApiResponse(responseCode = "200", description = "Encaminhamento registrado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    public ResponseEntity<AtendimentoResponse> encaminhar(
            @Valid @RequestBody EncaminharSolicitacaoRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        Long professorId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.ok(atendimentoService.encaminhar(request, professorId));
    }

    @PostMapping
    @PreAuthorize("hasRole('PROFESSOR')")
    @Operation(summary = "Criar atendimento", description = "Registra o atendimento. Se a máquina permanecer em manutenção ou parada, o atendimento continua em andamento e a solicitação permanece em manutenção.")
    @ApiResponse(responseCode = "201", description = "Atendimento criado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    public ResponseEntity<AtendimentoResponse> criar(
            @Valid @RequestBody AtendimentoRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        Long professorId = Long.valueOf(jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(atendimentoService.criar(request, professorId));
    }

    @GetMapping
    @PreAuthorize("hasRole('PROFESSOR')")
    @Operation(summary = "Listar atendimentos", description = "Retorna os atendimentos, do mais recente para o mais antigo.")
    @ApiResponse(responseCode = "200", description = "Lista retornada")
    public ResponseEntity<List<AtendimentoResponse>> listarTodos() {
        return ResponseEntity.ok(atendimentoService.listarTodos());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('PROFESSOR')")

    @Operation(summary = "Buscar atendimento", description = "Busca um atendimento pelo ID.")
    @ApiResponse(responseCode = "200", description = "Atendimento encontrado")
    @ApiResponse(responseCode = "404", description = "Atendimento não encontrado")
    public ResponseEntity<AtendimentoResponse> buscarPorId(
            @Parameter(description = "ID do atendimento", example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(atendimentoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PROFESSOR')")
    @Operation(summary = "Atualizar atendimento", description = "Atualiza os dados editáveis. A solicitação vinculada, a data de início e o professor que registrou são preservados. O atendimento só é concluído quando a máquina fica operando.")
    @ApiResponse(responseCode = "200", description = "Atendimento atualizado")
    @ApiResponse(responseCode = "404", description = "Atendimento não encontrado")
    public ResponseEntity<AtendimentoResponse> atualizar(
            @Parameter(description = "ID do atendimento", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody AtendimentoRequest request) {
        return ResponseEntity.ok(atendimentoService.atualizar(id, request));
    }
}
