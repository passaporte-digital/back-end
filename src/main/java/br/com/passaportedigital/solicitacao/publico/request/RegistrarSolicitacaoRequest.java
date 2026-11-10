package br.com.passaportedigital.solicitacao.publico.request;

import br.com.passaportedigital.solicitacao.publico.CATEGORIA_TECNICA;
import br.com.passaportedigital.solicitacao.publico.PRIORIDADE;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegistrarSolicitacaoRequest(

        @NotNull(message = "A máquina é obrigatória.")
        Long maquinaId,

        @NotNull(message = "O tipo da solicitação é obrigatório.")
        CATEGORIA_TECNICA tipo,

        @NotBlank(message = "A descrição é obrigatória.")
        String descricao,

        @NotNull(message = "A prioridade é obrigatória.")
        PRIORIDADE prioridade

) {
}
