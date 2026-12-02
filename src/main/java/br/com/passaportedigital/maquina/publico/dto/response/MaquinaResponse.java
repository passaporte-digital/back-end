package br.com.passaportedigital.maquina.publico.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Dados retornados de uma máquina")
public record MaquinaResponse(
        @Schema(
                description = "Identificador único da máquina",
                example = "1"
        )
        Long id,

        @Schema(
                description = "Código único da máquina",
                example = "MAQ001"
        )
        String codigo,

        @Schema(
                description = "Nome da máquina",
                example = "Torno CNC"
        )
        String nome,

        @Schema(
                description = "Descrição detalhada da máquina",
                example = "Máquina utilizada para usinagem de peças"
        )
        String descricao,

        @Schema(
                description = "Status atual da máquina",
                example = "OPERANDO"
        )
        br.com.passaportedigital.maquina.publico.enums.StatusMaquina status,

        @Schema(
                description = "URL da foto da máquina",
                example = "https://exemplo.com/torno.jpg"
        )
        String urlFoto,
        @Schema(description = "Data e horário da última entrada em manutenção", example = "2026-12-02T14:30:00")
        LocalDateTime ultimaManutencaoEm
) {}
