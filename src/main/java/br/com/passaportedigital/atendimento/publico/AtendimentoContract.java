package br.com.passaportedigital.atendimento.publico;

import br.com.passaportedigital.atendimento.publico.dto.response.CategoriaDto;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Contrato público do módulo de Atendimento para consumo por outros módulos (como o Dashboard e Solicitações).
 */
public interface AtendimentoContract {

    /**
     * Retorna a quantidade de atendimentos agrupados por categoria técnica.
     */
    List<CategoriaDto> contarPorCategoria();

    /**
     * Retorna o nome do responsável pelo atendimento mais recente vinculado à solicitação, se houver.
     */
    Optional<String> findNomeResponsavelMaisRecentePorSolicitacaoId(Long solicitacaoId);

    /**
     * Retorna, em lote, o nome do responsável pelo atendimento mais recente de cada solicitação informada.
     */
    Map<Long, String> findNomesResponsaveisMaisRecentesPorSolicitacaoIds(Collection<Long> solicitacaoIds);
}
