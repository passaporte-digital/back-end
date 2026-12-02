package br.com.passaportedigital.dashboard.interno.service;

import br.com.passaportedigital.atendimento.publico.AtendimentoContract;
import br.com.passaportedigital.atendimento.publico.dto.response.CategoriaDto;
import br.com.passaportedigital.dashboard.publico.dto.response.DashboardDto;
import br.com.passaportedigital.dashboard.publico.dto.response.MaquinasDashboardDto;
import br.com.passaportedigital.dashboard.publico.dto.response.SolicitacoesDashboardDto;
import br.com.passaportedigital.maquina.publico.MaquinaContract;
import br.com.passaportedigital.solicitacao.publico.enums.CategoriaTecnica;
import br.com.passaportedigital.solicitacao.publico.SolicitacaoContract;
import br.com.passaportedigital.solicitacao.publico.dto.response.SolicitacaoMensalDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private SolicitacaoContract solicitacaoContract;

    @Mock
    private MaquinaContract maquinaContract;

    @Mock
    private AtendimentoContract atendimentoContract;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void deveAgregarMetricasEListasDosModulos() {
        var solicitacoesMensais = List.of(new SolicitacaoMensalDto(2026, 11, 8));
        var atendimentosPorCategoria = List.of(new CategoriaDto(CategoriaTecnica.MECANICA, 3));
        when(solicitacaoContract.countTotal()).thenReturn(12L);
        when(solicitacaoContract.countEmAnalise()).thenReturn(4L);
        when(solicitacaoContract.countEmManutencao()).thenReturn(5L);
        when(solicitacaoContract.countConcluidas()).thenReturn(3L);
        when(maquinaContract.countEmManutencao()).thenReturn(2L);
        when(maquinaContract.countOperando()).thenReturn(7L);
        when(maquinaContract.countParadas()).thenReturn(1L);
        when(solicitacaoContract.contarPorMes()).thenReturn(solicitacoesMensais);
        when(atendimentoContract.contarPorCategoria()).thenReturn(atendimentosPorCategoria);

        DashboardDto resultado = dashboardService.obterDadosDashboard();

        assertThat(resultado).isEqualTo(new DashboardDto(
                new SolicitacoesDashboardDto(12, 4, 5, 3),
                new MaquinasDashboardDto(2, 7, 1),
                solicitacoesMensais,
                atendimentosPorCategoria
        ));
        verify(solicitacaoContract).countTotal();
        verify(solicitacaoContract).countEmAnalise();
        verify(solicitacaoContract).countEmManutencao();
        verify(solicitacaoContract).countConcluidas();
        verify(solicitacaoContract).contarPorMes();
        verify(maquinaContract).countEmManutencao();
        verify(maquinaContract).countOperando();
        verify(maquinaContract).countParadas();
        verify(atendimentoContract).contarPorCategoria();
    }

    @Test
    void deveRetornarMetricasZeradasEListasVaziasQuandoContratosNaoTemDados() {
        when(solicitacaoContract.contarPorMes()).thenReturn(List.of());
        when(atendimentoContract.contarPorCategoria()).thenReturn(List.of());

        DashboardDto resultado = dashboardService.obterDadosDashboard();

        assertThat(resultado.solicitacoes()).isEqualTo(new SolicitacoesDashboardDto(0, 0, 0, 0));
        assertThat(resultado.maquinas()).isEqualTo(new MaquinasDashboardDto(0, 0, 0));
        assertThat(resultado.solicitacoesMensais()).isEmpty();
        assertThat(resultado.atendimentosPorCategoria()).isEmpty();
    }
}
