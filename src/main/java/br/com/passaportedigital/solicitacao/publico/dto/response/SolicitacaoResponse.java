package br.com.passaportedigital.solicitacao.publico.dto.response;

import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;

import java.time.LocalDateTime;

public record SolicitacaoResponse(
        Long id,
        String numero,
        Long maquinaId,
        String tipo,
        String descricao,
        String prioridade,
        String status,
        LocalDateTime criadoEm
) {

    public static SolicitacaoResponse from(Solicitacao solicitacao) {
        return new SolicitacaoResponse(
                solicitacao.getId(),
                solicitacao.getNumero(),
                solicitacao.getMaquina().getId(),
                solicitacao.getTipo(),
                solicitacao.getDescricao(),
                solicitacao.getPrioridade(),
                solicitacao.getStatus(),
                solicitacao.getCriadoEm()
        );
    }
}
