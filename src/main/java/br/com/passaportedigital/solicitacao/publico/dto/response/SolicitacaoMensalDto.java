package br.com.passaportedigital.solicitacao.publico.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Agrupamento mensal de solicitações criadas")
public record SolicitacaoMensalDto(
        @Schema(description = "Ano da solicitação", example = "2026")
        int ano,

        @Schema(description = "Mês da solicitação (1-12)", example = "10")
        int mes,

        @Schema(description = "Quantidade total de solicitações no mês", example = "15")
        long total
) {}
