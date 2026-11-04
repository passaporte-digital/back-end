package br.com.passaportedigital.atendimento.publico.dto.request;

import br.com.passaportedigital.atendimento.publico.STATUS_ATENDIMENTO;
import br.com.passaportedigital.solicitacao.publico.CATEGORIA_TECNICA;
import br.com.passaportedigital.solicitacao.publico.PRIORIDADE;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Schema(description = "Dados necessários para criar ou atualizar um atendimento")
public record AtendimentoRequest(
        @Schema(description = "ID da solicitação atendida", example = "12", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "O ID da solicitação é obrigatório")
        @Positive(message = "O ID da solicitação deve ser positivo")
        Long solicitacaoId,

        @Schema(description = "Data e hora de conclusão; nulo enquanto o atendimento estiver em andamento")
        LocalDateTime dataFim,

        @Schema(description = "Nome do responsável pelo serviço", example = "Carlos Silva", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "O nome do responsável é obrigatório")
        @Size(max = 50, message = "O nome do responsável deve ter no máximo 50 caracteres")
        String nomeResponsavel,

        @Schema(description = "Prioridade do atendimento", example = "ALTA", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "A prioridade é obrigatória")
        PRIORIDADE prioridade,

        @Schema(description = "Categoria técnica do serviço", example = "ELETRICA", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "A categoria técnica é obrigatória")
        CATEGORIA_TECNICA categoriaTecnica,

        @Schema(description = "Situação do atendimento", example = "EM_ANDAMENTO", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "O status do atendimento é obrigatório")
        STATUS_ATENDIMENTO status,

        @Schema(description = "Avaliação técnica do problema", example = "Foi identificado desgaste no componente.", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "O parecer técnico é obrigatório")
        @Size(max = 600, message = "O parecer técnico deve ter no máximo 600 caracteres")
        String parecerTecnico,

        @Schema(description = "Medidas para evitar que o problema se repita", example = "Realizar inspeção preventiva mensal.", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "As ações preventivas são obrigatórias")
        @Size(max = 200, message = "As ações preventivas devem ter no máximo 200 caracteres")
        String acoesPreventivas,

        @Schema(description = "Medidas executadas para corrigir o problema", example = "Substituição do componente desgastado.", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "As ações corretivas são obrigatórias")
        @Size(max = 200, message = "As ações corretivas devem ter no máximo 200 caracteres")
        String acoesCorretivas,

        @Schema(description = "Situação da máquina após a avaliação", example = "OPERANDO", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "O status da máquina é obrigatório")
        @Size(max = 30, message = "O status da máquina deve ter no máximo 30 caracteres")
        String statusMaquina
) {}
