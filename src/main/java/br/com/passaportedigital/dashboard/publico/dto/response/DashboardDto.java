package br.com.passaportedigital.dashboard.publico.dto.response;

import br.com.passaportedigital.atendimento.publico.dto.response.CategoriaDto;
import br.com.passaportedigital.solicitacao.publico.dto.response.SolicitacaoMensalDto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Dados consolidados do Dashboard para visão gerencial")
public record DashboardDto(
        @Schema(description = "Métricas consolidadas de solicitações")
        SolicitacoesDashboardDto solicitacoes,

        @Schema(description = "Métricas consolidadas de máquinas")
        MaquinasDashboardDto maquinas,

        @Schema(description = "Série temporal de solicitações por mês para gráfico")
        List<SolicitacaoMensalDto> solicitacoesMensais,

        @Schema(description = "Atendimentos agrupados por categoria técnica para gráfico")
        List<CategoriaDto> atendimentosPorCategoria
) {}
