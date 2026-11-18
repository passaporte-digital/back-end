package br.com.passaportedigital.solicitacao.interno.service;

import br.com.passaportedigital.shared.exception.ConflictException;
import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.interno.repository.SolicitacaoRepository;
import br.com.passaportedigital.solicitacao.publico.CATEGORIA_TECNICA;
import br.com.passaportedigital.solicitacao.publico.PRIORIDADE;
import br.com.passaportedigital.solicitacao.publico.STATUS_SOLICITACAO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:passaporte-concurrency;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@ActiveProfiles("test")
class SolicitacaoConcurrentIntegrationTest {

    @Autowired
    private SolicitacaoRepository solicitacaoRepository;

    @Autowired
    private SolicitacaoService solicitacaoService;

    @Test
    void deveSerializarCancelamentosConcorrentesDaMesmaSolicitacao() throws Exception {
        Solicitacao solicitacao = solicitacaoRepository.saveAndFlush(Solicitacao.builder()
                .numero("SOL-CONCURRENCY-" + System.nanoTime())
                .solicitanteId(77L)
                .maquinaId(88L)
                .tipo(CATEGORIA_TECNICA.MECANICA)
                .descricao("Registro sintético para teste concorrente")
                .prioridade(PRIORIDADE.MEDIA)
                .status(STATUS_SOLICITACAO.EM_ANALISE)
                .criadoEm(LocalDateTime.now())
                .build());

        CountDownLatch prontos = new CountDownLatch(2);
        CountDownLatch iniciar = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            var cancelamento = (java.util.concurrent.Callable<Integer>) () -> {
                prontos.countDown();
                if (!iniciar.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("As duas operações não chegaram ao ponto de disparo.");
                }
                try {
                    solicitacaoService.cancelarSolicitacao(solicitacao.getId(), 77L, false);
                    return 200;
                } catch (ConflictException e) {
                    return 409;
                }
            };

            Future<Integer> primeiro = executor.submit(cancelamento);
            Future<Integer> segundo = executor.submit(cancelamento);
            assertThat(prontos.await(5, TimeUnit.SECONDS)).isTrue();
            iniciar.countDown();

            assertThat(List.of(primeiro.get(10, TimeUnit.SECONDS), segundo.get(10, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(200, 409);
            assertThat(solicitacaoRepository.findById(solicitacao.getId()))
                    .get()
                    .extracting(Solicitacao::getStatus)
                    .isEqualTo(STATUS_SOLICITACAO.CANCELADO);
        } finally {
            executor.shutdownNow();
            solicitacaoRepository.deleteById(solicitacao.getId());
        }
    }
}
