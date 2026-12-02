package br.com.passaportedigital.dashboard.interno.service;

import br.com.passaportedigital.atendimento.publico.AtendimentoContract;
import br.com.passaportedigital.atendimento.publico.dto.response.CategoriaDto;
import br.com.passaportedigital.dashboard.publico.dto.response.DashboardDto;
import br.com.passaportedigital.dashboard.publico.dto.response.MaquinasDashboardDto;
import br.com.passaportedigital.dashboard.publico.dto.response.SolicitacoesDashboardDto;
import br.com.passaportedigital.maquina.publico.MaquinaContract;
import br.com.passaportedigital.solicitacao.publico.SolicitacaoContract;
import br.com.passaportedigital.solicitacao.publico.dto.response.SolicitacaoMensalDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Serviço responsável por agregar os dados do dashboard a partir dos contratos públicos dos módulos.
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final SolicitacaoContract solicitacaoContract;
    private final MaquinaContract maquinaContract;
    private final AtendimentoContract atendimentoContract;

    @Transactional(readOnly = true)
    public DashboardDto obterDadosDashboard() {
        SolicitacoesDashboardDto solicitacoes = new SolicitacoesDashboardDto(
                solicitacaoContract.countTotal(),
                solicitacaoContract.countEmAnalise(),
                solicitacaoContract.countEmManutencao(),
                solicitacaoContract.countConcluidas()
        );

        MaquinasDashboardDto maquinas = new MaquinasDashboardDto(
                maquinaContract.countEmManutencao(),
                maquinaContract.countOperando(),
                maquinaContract.countParadas()
        );

        List<SolicitacaoMensalDto> solicitacoesMensais = solicitacaoContract.contarPorMes();
        List<CategoriaDto> atendimentosPorCategoria = atendimentoContract.contarPorCategoria();

        return new DashboardDto(
                solicitacoes,
                maquinas,
                solicitacoesMensais,
                atendimentosPorCategoria
        );
    }
}
