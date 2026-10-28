package br.com.passaportedigital.solicitacao.publico.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegistrarSolicitacaoRequest(

        @NotNull(message = "A máquina é obrigatória.")
        Long maquinaId,

        @NotBlank(message = "O tipo da solicitação é obrigatório.")
        @Size(max = 50, message = "O tipo deve ter no máximo 50 caracteres.")
        String tipo,

        @NotBlank(message = "A descrição é obrigatória.")
        String descricao,

        @NotBlank(message = "A prioridade é obrigatória.")
        @Size(max = 30, message = "A prioridade deve ter no máximo 30 caracteres.")
        String prioridade

) {
}
