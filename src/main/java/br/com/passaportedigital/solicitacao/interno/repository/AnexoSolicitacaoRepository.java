package br.com.passaportedigital.solicitacao.interno.repository;

import br.com.passaportedigital.solicitacao.interno.entity.AnexoSolicitacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnexoSolicitacaoRepository extends JpaRepository<AnexoSolicitacao, Long> {

    List<AnexoSolicitacao> findBySolicitacaoId(Long solicitacaoId);

    long countBySolicitacaoId(Long solicitacaoId);
}
