package br.com.passaportedigital.solicitacao.publico;

import br.com.passaportedigital.solicitacao.publico.dto.response.SolicitacaoMensalDto;
import br.com.passaportedigital.solicitacao.publico.dto.response.SolicitacaoResponse;
import br.com.passaportedigital.solicitacao.publico.enums.Prioridade;

import java.util.List;
import java.util.Optional;

/**
 * Contrato público do módulo de Solicitação para consumo por outros módulos (como o Dashboard).
 */
public interface SolicitacaoContract {

    /**
     * Total geral de solicitações registradas.
     */
    long countTotal();

    /**
     * Quantidade de solicitações com status "Em análise".
     */
    long countEmAnalise();

    /**
     * Quantidade de solicitações com status "Em manutenção".
     */
    long countEmManutencao();

    /**
     * Quantidade de solicitações com status "Concluída".
     */
    long countConcluidas();

    /**
     * Quantidade de solicitações agrupadas por mês e ano.
     */
    List<SolicitacaoMensalDto> contarPorMes();

    /**
     * Verifica se uma solicitação existe pelo ID.
     */
    boolean existsById(Long id);

    /**
     * Busca dados públicos de uma solicitação pelo ID.
     */
    Optional<SolicitacaoResponse> findById(Long id);

    /**
     * Conclui uma solicitação pelo ID.
     */
    void concluir(Long solicitacaoId);

    void reabrirParaManutencao(Long solicitacaoId);

    void encaminhar(Long solicitacaoId, Prioridade prioridade);

    /**
     * Cancela uma solicitação pelo ID, respeitando as permissões do usuário.
     */
    void cancelar(Long solicitacaoId, Long usuarioId, boolean isProfessor);
}
