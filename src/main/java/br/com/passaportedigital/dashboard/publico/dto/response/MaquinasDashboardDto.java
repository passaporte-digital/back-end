package br.com.passaportedigital.dashboard.publico.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Métricas agregadas sobre o status das máquinas")
public record MaquinasDashboardDto(
        @Schema(description = "Quantidade de máquinas em manutenção", example = "3")
        long emManutencao,

        @Schema(description = "Quantidade de máquinas operando", example = "12")
        long operando,

        @Schema(description = "Quantidade de máquinas paradas", example = "1")
        long paradas
) {}
