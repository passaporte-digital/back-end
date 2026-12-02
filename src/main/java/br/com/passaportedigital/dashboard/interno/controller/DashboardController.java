package br.com.passaportedigital.dashboard.interno.controller;

import br.com.passaportedigital.dashboard.interno.service.DashboardService;
import br.com.passaportedigital.dashboard.publico.dto.response.DashboardDto;
import br.com.passaportedigital.shared.config.SwaggerConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Visão gerencial e indicadores agregados de máquinas, solicitações e atendimentos")
@SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    @PreAuthorize("hasRole('PROFESSOR')")
    @Operation(
            summary = "Obter dados do dashboard",
            description = "Retorna métricas consolidadas sobre status de solicitações, status de máquinas, solicitações mensais e atendimentos por categoria. Acesso restrito a professores."
    )
    @ApiResponse(responseCode = "200", description = "Dados do dashboard retornados com sucesso")
    @ApiResponse(responseCode = "401", description = "Não autenticado")
    @ApiResponse(responseCode = "403", description = "Acesso negado (apenas perfil PROFESSOR)")
    public ResponseEntity<DashboardDto> obterDashboard() {
        return ResponseEntity.ok(dashboardService.obterDadosDashboard());
    }
}
