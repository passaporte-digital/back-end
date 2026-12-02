package br.com.passaportedigital.atendimento.publico.dto.request;

import br.com.passaportedigital.solicitacao.publico.enums.CategoriaTecnica;
import br.com.passaportedigital.solicitacao.publico.enums.Prioridade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record EncaminharSolicitacaoRequest(
        @NotNull(message = "O ID da solicitação é obrigatório")
        @Positive(message = "O ID da solicitação deve ser positivo")
        Long solicitacaoId,

        @NotNull(message = "A prioridade é obrigatória")
        Prioridade prioridade,

        @NotNull(message = "A categoria técnica é obrigatória")
        CategoriaTecnica categoriaTecnica,

        @NotBlank(message = "O nome do técnico é obrigatório")
        @Size(max = 50, message = "O nome do técnico deve ter no máximo 50 caracteres")
        String nomeResponsavel
) {}
