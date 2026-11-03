package br.com.passaportedigital.atendimento.publico.dto.request;

import br.com.passaportedigital.atendimento.publico.STATUS_ATENDIMENTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Schema(description = "Dados necessarios para criar ou atualizar um atendimento")
public record AtendimentoRequest(
        @Schema(description = "ID da solicitacao atendida", example = "12", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "O ID da solicitacao e obrigatorio")
        @Positive(message = "O ID da solicitacao deve ser positivo")
        Long solicitacaoId,

        @Schema(description = "Data e hora de conclusao; nulo enquanto o atendimento estiver em andamento")
        LocalDateTime dataFim,

        @Schema(description = "Nome do responsavel pelo servico", example = "Carlos Silva", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "O nome do responsavel e obrigatorio")
        @Size(max = 50, message = "O nome do responsavel deve ter no maximo 50 caracteres")
        String nomeResponsavel,

        @Schema(description = "Prioridade do atendimento", example = "ALTA", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "A prioridade e obrigatoria")
        @Size(max = 20, message = "A prioridade deve ter no maximo 20 caracteres")
        String prioridade,

        @Schema(description = "Categoria tecnica do servico", example = "ELETRICA", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "A categoria tecnica e obrigatoria")
        @Size(max = 50, message = "A categoria tecnica deve ter no maximo 50 caracteres")
        String categoriaTecnica,

        @Schema(description = "Situacao do atendimento", example = "EM_ANDAMENTO", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "O status do atendimento e obrigatorio")
        STATUS_ATENDIMENTO status,

        @Schema(description = "Avaliacao tecnica do problema", example = "Foi identificado desgaste no componente.", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "O parecer tecnico e obrigatorio")
        @Size(max = 600, message = "O parecer tecnico deve ter no maximo 600 caracteres")
        String parecerTecnico,

        @Schema(description = "Medidas para evitar que o problema se repita", example = "Realizar inspecao preventiva mensal.", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "As acoes preventivas sao obrigatorias")
        @Size(max = 200, message = "As acoes preventivas devem ter no maximo 200 caracteres")
        String acoesPreventivas,

        @Schema(description = "Medidas executadas para corrigir o problema", example = "Substituicao do componente desgastado.", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "As acoes corretivas sao obrigatorias")
        @Size(max = 200, message = "As acoes corretivas devem ter no maximo 200 caracteres")
        String acoesCorretivas,

        @Schema(description = "Situacao da maquina apos a avaliacao", example = "ATIVA", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "O status da maquina e obrigatorio")
        @Size(max = 30, message = "O status da maquina deve ter no maximo 30 caracteres")
        String statusMaquina
) {}
