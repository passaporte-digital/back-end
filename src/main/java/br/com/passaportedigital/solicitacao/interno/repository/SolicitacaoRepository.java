package br.com.passaportedigital.solicitacao.interno.repository;

import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.publico.STATUS_SOLICITACAO;
import br.com.passaportedigital.solicitacao.publico.response.SolicitacaoMensalDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SolicitacaoRepository extends JpaRepository<Solicitacao, Long> {

    List<Solicitacao> findBySolicitanteId(Long solicitanteId);

    long countByStatus(STATUS_SOLICITACAO status);

    @Query("""
        SELECT new br.com.passaportedigital.solicitacao.publico.response.SolicitacaoMensalDto(
            YEAR(s.criadoEm),
            MONTH(s.criadoEm),
            COUNT(s)
        )
        FROM Solicitacao s
        GROUP BY YEAR(s.criadoEm), MONTH(s.criadoEm)
        ORDER BY YEAR(s.criadoEm) ASC, MONTH(s.criadoEm) ASC
    """)
    List<SolicitacaoMensalDto> contarSolicitacoesPorMes();
}
