package br.com.passaportedigital.atendimento.interno.repository;

import br.com.passaportedigital.atendimento.interno.entity.Atendimento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AtendimentoRepository extends JpaRepository<Atendimento, Long> {
    boolean existsBySolicitacaoId(Long solicitacaoId);
}
