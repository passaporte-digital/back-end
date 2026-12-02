package br.com.passaportedigital.solicitacao.publico.dto.response;

import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.publico.enums.CategoriaTecnica;
import br.com.passaportedigital.solicitacao.publico.enums.Prioridade;
import br.com.passaportedigital.solicitacao.publico.enums.StatusSolicitacao;

import java.time.LocalDateTime;

public record SolicitacaoResponse(
        Long id,
        String numero,
        Long solicitanteId,
        Long maquinaId,
        CategoriaTecnica tipo,
        String descricao,
        Prioridade prioridade,
        StatusSolicitacao status,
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
