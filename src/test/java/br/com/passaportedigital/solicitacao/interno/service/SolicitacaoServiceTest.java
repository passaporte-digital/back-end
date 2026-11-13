package br.com.passaportedigital.solicitacao.interno.service;

import br.com.passaportedigital.atendimento.interno.repository.AtendimentoRepository;
import br.com.passaportedigital.identidade.publico.IdentityContract;
import br.com.passaportedigital.maquina.publico.MaquinaContract;
import br.com.passaportedigital.shared.exception.ConflictException;
import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.interno.repository.SolicitacaoRepository;
import br.com.passaportedigital.solicitacao.publico.PRIORIDADE;
import br.com.passaportedigital.solicitacao.publico.STATUS_SOLICITACAO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
    @Mock AtendimentoRepository atendimentoRepository;

    @InjectMocks SolicitacaoService solicitacaoService;

    @Test
    void encaminharAtualizaPrioridadeEStatusDeSolicitacaoEmAnalise() {
        Solicitacao solicitacao = solicitacao(STATUS_SOLICITACAO.EM_ANALISE);
        when(solicitacaoRepository.findById(1L)).thenReturn(Optional.of(solicitacao));
        when(solicitacaoRepository.save(solicitacao)).thenReturn(solicitacao);

        Solicitacao resultado = solicitacaoService.encaminharSolicitacao(1L, PRIORIDADE.ALTA);

        assertThat(resultado.getStatus()).isEqualTo(STATUS_SOLICITACAO.EM_MANUTENCAO);
        assertThat(resultado.getPrioridade()).isEqualTo(PRIORIDADE.ALTA);
        verify(solicitacaoRepository).save(solicitacao);
    }

    @Test
    void encaminharRejeitaSolicitacaoConcluida() {
        rejeitarEncaminhamentoDeStatusTerminal(STATUS_SOLICITACAO.CONCLUIDA);
    }

    @Test
    void encaminharRejeitaSolicitacaoCancelada() {
        rejeitarEncaminhamentoDeStatusTerminal(STATUS_SOLICITACAO.CANCELADO);
    }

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
    void reabrirParaManutencaoRejeitaSolicitacaoCancelada() {
        Solicitacao solicitacao = solicitacao(STATUS_SOLICITACAO.CANCELADO);
        when(solicitacaoRepository.findById(1L)).thenReturn(Optional.of(solicitacao));

        assertThatThrownBy(() -> solicitacaoService.reabrirParaManutencao(1L))
                .isInstanceOf(ConflictException.class);

        assertThat(solicitacao.getStatus()).isEqualTo(STATUS_SOLICITACAO.CANCELADO);
        verify(solicitacaoRepository, never()).save(solicitacao);
    }

    private void rejeitarEncaminhamentoDeStatusTerminal(STATUS_SOLICITACAO status) {
        Solicitacao solicitacao = solicitacao(status);
        when(solicitacaoRepository.findById(1L)).thenReturn(Optional.of(solicitacao));

        assertThatThrownBy(() -> solicitacaoService.encaminharSolicitacao(1L, PRIORIDADE.ALTA))
                .isInstanceOf(ConflictException.class);

        assertThat(solicitacao.getStatus()).isEqualTo(status);
        verify(solicitacaoRepository, never()).save(solicitacao);
    }

    private Solicitacao solicitacao(STATUS_SOLICITACAO status) {
        return Solicitacao.builder()
                .id(1L)
                .prioridade(PRIORIDADE.MEDIA)
                .status(status)
                .build();
    }
}
