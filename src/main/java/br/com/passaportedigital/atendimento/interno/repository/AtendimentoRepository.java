package br.com.passaportedigital.atendimento.interno.repository;

import br.com.passaportedigital.atendimento.interno.entity.Atendimento;
import br.com.passaportedigital.atendimento.publico.dto.response.CategoriaDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface AtendimentoRepository extends JpaRepository<Atendimento, Long> {

    @Query("""
        SELECT new br.com.passaportedigital.atendimento.publico.dto.response.CategoriaDto(
            a.categoriaTecnica,
            COUNT(a)
        )
        FROM Atendimento a
        GROUP BY a.categoriaTecnica
    """)
    List<CategoriaDto> contarPorCategoriaTecnica();
    boolean existsBySolicitacaoId(Long solicitacaoId);
    Optional<Atendimento> findFirstBySolicitacaoIdOrderByDataInicioDesc(Long solicitacaoId);

    @Query("""
        SELECT a.solicitacaoId, a.nomeResponsavel
        FROM Atendimento a
        WHERE a.solicitacaoId IN :solicitacaoIds
        ORDER BY a.dataInicio DESC, a.id DESC
    """)
    List<Object[]> findResponsaveisPorSolicitacaoIds(@Param("solicitacaoIds") Collection<Long> solicitacaoIds);
}
