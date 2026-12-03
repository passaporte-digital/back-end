package br.com.passaportedigital.atendimento.publico.dto.response;

import br.com.passaportedigital.solicitacao.publico.enums.CategoriaTecnica;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Agrupamento de atendimentos por categoria técnica")
public record CategoriaDto(
        @Schema(description = "Nome da categoria técnica", example = "MECANICA")
        CategoriaTecnica categoria,

        @Schema(description = "Quantidade de atendimentos na categoria", example = "10")
        long total
) {}
