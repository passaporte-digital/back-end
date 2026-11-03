package br.com.passaportedigital.atendimento.publico.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Agrupamento de atendimentos por categoria técnica")
public record CategoriaDto(
        @Schema(description = "Nome da categoria técnica", example = "MECANICA")
        String categoria,

        @Schema(description = "Quantidade de atendimentos na categoria", example = "10")
        long total
) {}
