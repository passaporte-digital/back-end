package br.com.passaportedigital.dashboard.publico.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Métricas agregadas sobre o status das solicitações")
public record SolicitacoesDashboardDto(
        @Schema(description = "Total geral de solicitações", example = "50")
        long total,

        @Schema(description = "Solicitações em análise", example = "10")
        long emAnalise,

        @Schema(description = "Solicitações em manutenção", example = "5")
        long emManutencao,

        @Schema(description = "Solicitações concluídas", example = "35")
        long concluidas
) {}
