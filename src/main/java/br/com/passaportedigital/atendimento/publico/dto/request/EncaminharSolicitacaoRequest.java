package br.com.passaportedigital.atendimento.publico.dto.request;

import br.com.passaportedigital.solicitacao.publico.CATEGORIA_TECNICA;
import br.com.passaportedigital.solicitacao.publico.PRIORIDADE;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record EncaminharSolicitacaoRequest(
        @NotNull(message = "O ID da solicitação é obrigatório")
        @Positive(message = "O ID da solicitação deve ser positivo")
        Long solicitacaoId,

        @NotBlank(message = "A propriedade é obrigatória")
        @Size(max = 20, message = "A prioridade deve ter no máximo 20 caracteres")
        PRIORIDADE prioridade,

        @NotBlank(message = "A categoria técnica é obrigatória")
        @Size(max = 50, message = "A categoria deve ter no máximo 50 caracteres")
        CATEGORIA_TECNICA categoriaTecnica,

        @NotBlank(message = "O nome do técnico é obrigatório")
        @Size(max = 50, message = "O nome do técnico deve ter no máximo 50 caracteres")
        String nomeResponsavel
) {}
