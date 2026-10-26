package br.com.passaportedigital.maquina.publico.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para cadastrar ou atualizar uma máquina")
public record MaquinaRequest(
        @Schema(
                description = "Nome da máquina",
                example = "Torno CNC",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
        String nome,

        @Schema(
                description = "Descrição detalhada da máquina",
                example = "Máquina utilizada para usinagem de peças",
                requiredMode = Schema.RequiredMode.NOT_REQUIRED
        )
        @Size(max = 500, message = "Descrição deve ter no máximo 500 caracteres")
        String descricao,

        @Schema(
                description = "URL da foto da máquina",
                example = "https://exemplo.com/torno.jpg",
                requiredMode = Schema.RequiredMode.NOT_REQUIRED
        )
        @Size(max = 500, message = "URL da foto deve ter no máximo 500 caracteres")
        String urlFoto
) {}
