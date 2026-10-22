package br.com.passaportedigital.maquina.publico.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados para cadastrar ou atualizar uma máquina")
public record MaquinaRequest(
        @Schema(
                description = "Nome da máquina",
                example = "Torno CNC",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String nome,

        @Schema(
                description = "Descrição detalhada da máquina",
                example = "Máquina utilizada para usinagem de peças",
                requiredMode = Schema.RequiredMode.NOT_REQUIRED
        )
        String descricao,

        @Schema(
                description = "URL da foto da máquina",
                example = "https://exemplo.com/torno.jpg",
                requiredMode = Schema.RequiredMode.NOT_REQUIRED
        )
        String urlFoto
) {}
