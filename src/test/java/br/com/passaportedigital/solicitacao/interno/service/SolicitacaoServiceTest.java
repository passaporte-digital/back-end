package br.com.passaportedigital.solicitacao.interno.service;

import br.com.passaportedigital.atendimento.publico.AtendimentoContract;
import br.com.passaportedigital.identidade.publico.IdentityContract;
import br.com.passaportedigital.maquina.publico.MaquinaContract;
import br.com.passaportedigital.shared.exception.ConflictException;
import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.interno.repository.SolicitacaoRepository;
import br.com.passaportedigital.solicitacao.publico.CATEGORIA_TECNICA;
import br.com.passaportedigital.solicitacao.publico.PRIORIDADE;
import br.com.passaportedigital.solicitacao.publico.STATUS_SOLICITACAO;
import br.com.passaportedigital.solicitacao.publico.response.SolicitacaoResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SolicitacaoServiceTest {

    @Mock SolicitacaoRepository solicitacaoRepository;
    @Mock MaquinaContract maquinaContract;
    @Mock IdentityContract identityContract;
    @Mock AtendimentoContract atendimentoContract;

    @InjectMocks SolicitacaoService solicitacaoService;

    @Test
    void reabrirParaManutencaoRetomaSolicitacaoConcluida() {
        Solicitacao solicitacao = solicitacao(STATUS_SOLICITACAO.CONCLUIDA);
        when(solicitacaoRepository.findById(1L)).thenReturn(Optional.of(solicitacao));
        when(solicitacaoRepository.save(solicitacao)).thenReturn(solicitacao);

        solicitacaoService.reabrirParaManutencao(1L);

        assertThat(solicitacao.getStatus()).isEqualTo(STATUS_SOLICITACAO.EM_MANUTENCAO);
        verify(solicitacaoRepository).save(solicitacao);
    }

    @Test
    void reabrirParaManutencaoNaoReabreSolicitacaoCancelada() {
        Solicitacao solicitacao = solicitacao(STATUS_SOLICITACAO.CANCELADO);
        when(solicitacaoRepository.findById(1L)).thenReturn(Optional.of(solicitacao));

        assertThatThrownBy(() -> solicitacaoService.reabrirParaManutencao(1L))
                .isInstanceOf(ConflictException.class);

        assertThat(solicitacao.getStatus()).isEqualTo(STATUS_SOLICITACAO.CANCELADO);
        verify(solicitacaoRepository, never()).save(solicitacao);
    }

    @Test
    void toResponsePreencheResponsavelQuandoAtendimentoExiste() {
        Solicitacao solicitacao = solicitacaoCompleta();
        when(atendimentoContract.findNomeResponsavelMaisRecentePorSolicitacaoId(1L))
                .thenReturn(Optional.of("Prof. Carlos"));

        SolicitacaoResponse response = solicitacaoService.toResponse(solicitacao);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.numero()).isEqualTo("SOL-2026-0001");
        assertThat(response.nomeResponsavel()).isEqualTo("Prof. Carlos");
        verify(atendimentoContract).findNomeResponsavelMaisRecentePorSolicitacaoId(1L);
    }

    @Test
    void toResponseDeixaResponsavelNuloQuandoNaoHaAtendimento() {
        Solicitacao solicitacao = solicitacaoCompleta();
        when(atendimentoContract.findNomeResponsavelMaisRecentePorSolicitacaoId(1L))
                .thenReturn(Optional.empty());

        SolicitacaoResponse response = solicitacaoService.toResponse(solicitacao);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.nomeResponsavel()).isNull();
        verify(atendimentoContract).findNomeResponsavelMaisRecentePorSolicitacaoId(1L);
    }

    private Solicitacao solicitacao(STATUS_SOLICITACAO status) {
        return Solicitacao.builder()
                .id(1L)
                .status(status)
                .build();
    }

    private Solicitacao solicitacaoCompleta() {
        return Solicitacao.builder()
                .id(1L)
                .numero("SOL-2026-0001")
                .solicitanteId(10L)
                .maquinaId(20L)
                .tipo(CATEGORIA_TECNICA.MECANICA)
                .descricao("Problema no motor")
                .prioridade(PRIORIDADE.ALTA)
                .status(STATUS_SOLICITACAO.EM_ANALISE)
                .criadoEm(LocalDateTime.now())
                .build();
    }
}
