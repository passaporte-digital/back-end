package br.com.passaportedigital.solicitacao.publico.dto;

import java.util.List;
import java.util.Optional;

public interface SolicitacaoContract {

    /**
     * Busca os dados públicos de uma solicitação pelo ID.
     */
    Optional<SolicitacaoDto> findById(Long solicitacaoId);

    /**
     * Lista as solicitações vinculadas a determinado aluno.
     */
    List<SolicitacaoDto> findBySolicitanteId(Long solicitanteId);
}
