package br.com.passaportedigital.dashboard.interno.controller;

import br.com.passaportedigital.atendimento.publico.dto.response.CategoriaDto;
import br.com.passaportedigital.dashboard.publico.dto.response.DashboardDto;
import br.com.passaportedigital.dashboard.publico.dto.response.MaquinasDashboardDto;
import br.com.passaportedigital.dashboard.publico.dto.response.SolicitacoesDashboardDto;
import br.com.passaportedigital.solicitacao.publico.enums.CategoriaTecnica;
import br.com.passaportedigital.solicitacao.publico.dto.response.SolicitacaoMensalDto;
import br.com.passaportedigital.support.AbstractControllerWebTest;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DashboardControllerWebTest extends AbstractControllerWebTest {

    @Test
    void deveRetornarDashboardParaProfessor() throws Exception {
        when(dashboardService.obterDadosDashboard()).thenReturn(new DashboardDto(
                new SolicitacoesDashboardDto(1, 1, 0, 0), new MaquinasDashboardDto(0, 1, 0),
                List.of(new SolicitacaoMensalDto(2026, 11, 1)), List.of(new CategoriaDto(CategoriaTecnica.MECANICA, 1))));
        mockMvc.perform(get("/dashboard").with(jwtFor("9", "PROFESSOR")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.solicitacoes.total").value(1));
    }

    @Test
    void deveBloquearAlunoNoDashboard() throws Exception {
        mockMvc.perform(get("/dashboard").with(jwtFor("7", "ALUNO"))).andExpect(status().isForbidden());
    }
}
