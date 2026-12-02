package br.com.passaportedigital.solicitacao.interno.repository;

import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.publico.enums.StatusSolicitacao;
import br.com.passaportedigital.solicitacao.publico.dto.response.SolicitacaoMensalDto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SolicitacaoRepository extends JpaRepository<Solicitacao, Long> {

    List<Solicitacao> findBySolicitanteId(Long solicitanteId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Solicitacao s where s.id = :id")
    Optional<Solicitacao> findByIdForUpdate(@Param("id") Long id);

    long countByStatus(StatusSolicitacao status);

    long countByStatusNot(StatusSolicitacao status);

    @Query("""
        SELECT new br.com.passaportedigital.solicitacao.publico.dto.response.SolicitacaoMensalDto(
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
