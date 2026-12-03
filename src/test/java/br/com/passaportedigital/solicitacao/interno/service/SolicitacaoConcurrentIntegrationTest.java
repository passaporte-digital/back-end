package br.com.passaportedigital.solicitacao.interno.service;

import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.interno.repository.SolicitacaoRepository;
import br.com.passaportedigital.solicitacao.publico.enums.CategoriaTecnica;
import br.com.passaportedigital.solicitacao.publico.enums.Prioridade;
import br.com.passaportedigital.solicitacao.publico.enums.StatusSolicitacao;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:passaporte-concurrency;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SolicitacaoConcurrentIntegrationTest {

    @Autowired
    private SolicitacaoRepository solicitacaoRepository;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveSerializarCancelamentosConcorrentesDaMesmaSolicitacao() throws Exception {
        Solicitacao solicitacao = solicitacaoRepository.saveAndFlush(Solicitacao.builder()
                .numero("SOL-CONCURRENCY-" + System.nanoTime())
                .solicitanteId(77L)
                .maquinaId(88L)
                .tipo(CategoriaTecnica.MECANICA)
                .descricao("Registro sintético para teste concorrente")
                .prioridade(Prioridade.MEDIA)
                .status(StatusSolicitacao.EM_ANALISE)
                .criadoEm(LocalDateTime.now())
                .build());

        CountDownLatch prontos = new CountDownLatch(2);
        CountDownLatch iniciar = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            var cancelamento = (java.util.concurrent.Callable<Integer>) () -> {
                prontos.countDown();
                if (!iniciar.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("As duas requisições não chegaram ao ponto de disparo.");
                }
                return mockMvc.perform(patch("/solicitacoes/{id}/cancelar", solicitacao.getId())
                                .with(jwt().jwt(token -> token.subject("77"))
                                        .authorities(new SimpleGrantedAuthority("ROLE_ALUNO"))))
                        .andReturn()
                        .getResponse()
                        .getStatus();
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
                    .isEqualTo(StatusSolicitacao.CANCELADO);
        } finally {
            executor.shutdownNow();
            solicitacaoRepository.deleteById(solicitacao.getId());
        }
    }
}
