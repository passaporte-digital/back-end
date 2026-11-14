package br.com.passaportedigital.solicitacao.publico.response;

import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.publico.CATEGORIA_TECNICA;
import br.com.passaportedigital.solicitacao.publico.PRIORIDADE;
import br.com.passaportedigital.solicitacao.publico.STATUS_SOLICITACAO;

import java.time.LocalDateTime;

public record SolicitacaoResponse(
        Long id,
        String numero,
        Long solicitanteId,
        Long maquinaId,
        CATEGORIA_TECNICA tipo,
        String descricao,
        PRIORIDADE prioridade,
        STATUS_SOLICITACAO status,
        LocalDateTime criadoEm,
        String nomeResponsavel
) {

    /** Conversão usada quando ainda não é necessário consultar um atendimento. */
    public static SolicitacaoResponse from(Solicitacao solicitacao) {
        return from(solicitacao, null);
    }

    /** Conversão usada nas listagens que também exibem o responsável pelo atendimento. */
    public static SolicitacaoResponse from(Solicitacao solicitacao, String nomeResponsavel) {
        return new SolicitacaoResponse(
                solicitacao.getId(),
                solicitacao.getNumero(),
                solicitacao.getSolicitanteId(),
                solicitacao.getMaquinaId(),
                solicitacao.getTipo(),
                solicitacao.getDescricao(),
                solicitacao.getPrioridade(),
                solicitacao.getStatus(),
                solicitacao.getCriadoEm(),
                nomeResponsavel
        );
    }
}
