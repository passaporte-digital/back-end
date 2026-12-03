package br.com.passaportedigital.solicitacao.interno.repository;

import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.publico.enums.CategoriaTecnica;
import br.com.passaportedigital.solicitacao.publico.enums.Prioridade;
import br.com.passaportedigital.solicitacao.publico.enums.StatusSolicitacao;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:passaporte-jpa-test;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@ActiveProfiles("test")
class SolicitacaoRepositoryDataJpaTest {

    @Autowired
    private SolicitacaoRepository repository;

    @Test
    void devePersistirEConsultarSolicitacaoPorSolicitante() {
        Solicitacao solicitacao = repository.saveAndFlush(Solicitacao.builder()
                .numero("SOL-TEST-REPOSITORY-01")
                .solicitanteId(10L)
                .maquinaId(20L)
                .tipo(CategoriaTecnica.MECANICA)
                .descricao("Falha de teste no eixo")
                .prioridade(Prioridade.MEDIA)
                .status(StatusSolicitacao.EM_ANALISE)
                .criadoEm(LocalDateTime.now())
                .build());

        assertThat(repository.findBySolicitanteId(10L))
                .extracting(Solicitacao::getId)
                .contains(solicitacao.getId());
    }

    @Test
    void deveCarregarSolicitacaoComBloqueioParaAtualizacao() {
        Solicitacao solicitacao = repository.saveAndFlush(Solicitacao.builder()
                .numero("SOL-TEST-LOCK-01")
                .solicitanteId(11L)
                .maquinaId(21L)
                .tipo(CategoriaTecnica.ELETRICA)
                .descricao("Solicitação para exercitar o lock")
                .prioridade(Prioridade.ALTA)
                .status(StatusSolicitacao.EM_ANALISE)
                .criadoEm(LocalDateTime.now())
                .build());

        assertThat(repository.findByIdForUpdate(solicitacao.getId()))
                .isPresent()
                .get()
                .extracting(Solicitacao::getId)
                .isEqualTo(solicitacao.getId());
    }
}
