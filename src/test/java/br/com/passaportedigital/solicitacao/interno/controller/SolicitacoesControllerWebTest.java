package br.com.passaportedigital.solicitacao.interno.controller;

import br.com.passaportedigital.shared.exception.ConflictException;
import br.com.passaportedigital.shared.exception.ForbiddenException;
import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.publico.enums.CategoriaTecnica;
import br.com.passaportedigital.solicitacao.publico.enums.Prioridade;
import br.com.passaportedigital.solicitacao.publico.enums.StatusSolicitacao;
import br.com.passaportedigital.solicitacao.publico.dto.response.SolicitacaoResponse;
import br.com.passaportedigital.support.AbstractControllerWebTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SolicitacoesControllerWebTest extends AbstractControllerWebTest {

    @Test
    void deveExecutarFluxosDeSolicitacoes() throws Exception {
        Solicitacao s = solicitacao();
        SolicitacaoResponse response = SolicitacaoResponse.from(s);
        when(solicitacaoService.registrar(eq(7L), eq(1L), eq(CategoriaTecnica.MECANICA), eq("Ruído no eixo"), eq(Prioridade.MEDIA))).thenReturn(s);
        when(solicitacaoService.encaminharSolicitacao(1L, Prioridade.ALTA)).thenReturn(s);
        when(solicitacaoService.listarTodas()).thenReturn(List.of(s));
        when(solicitacaoService.listarPorSolicitante(7L)).thenReturn(List.of(s));
        when(atendimentoService.findNomeResponsavelMaisRecentePorSolicitacaoId(1L)).thenReturn(Optional.empty());
        when(atendimentoService.findNomesResponsaveisMaisRecentesPorSolicitacaoIds(List.of(1L)))
                .thenReturn(Map.of(1L, "Prof. Carlos"));
        when(solicitacaoService.toResponse(eq(s), any())).thenReturn(response);

        mockMvc.perform(post("/solicitacoes").with(jwtFor("7", "ALUNO")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maquinaId\":1,\"tipo\":\"MECANICA\",\"descricao\":\"Ruído no eixo\",\"prioridade\":\"MEDIA\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("EM_ANALISE"));
        mockMvc.perform(patch("/solicitacoes/1/encaminhar").param("prioridade", "ALTA").with(jwtFor("9", "PROFESSOR")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/solicitacoes").with(jwtFor("9", "PROFESSOR")))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(1));
        mockMvc.perform(get("/solicitacoes/minhas").with(jwtFor("7", "ALUNO")))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].solicitanteId").value(7));
    }

    @Test
    void deveCancelarSolicitacaoPeloEndpointHttpComoAlunoDono() throws Exception {
        Solicitacao s = solicitacao();
        s.setStatus(StatusSolicitacao.CANCELADO);
        SolicitacaoResponse response = SolicitacaoResponse.from(s);
        when(solicitacaoService.cancelarSolicitacao(1L, 7L, false)).thenReturn(s);
        when(atendimentoService.findNomeResponsavelMaisRecentePorSolicitacaoId(1L)).thenReturn(Optional.empty());
        when(solicitacaoService.toResponse(eq(s), any())).thenReturn(response);

        mockMvc.perform(patch("/solicitacoes/1/cancelar").with(jwtFor("7", "ALUNO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADO"));

        verify(solicitacaoService).cancelarSolicitacao(1L, 7L, false);
    }

    @Test
    void deveRetornarForbiddenAoCancelarSolicitacaoDeOutroAlunoPeloHttp() throws Exception {
        when(solicitacaoService.cancelarSolicitacao(1L, 7L, false))
                .thenThrow(new ForbiddenException("Você só pode cancelar suas próprias solicitações"));

        mockMvc.perform(patch("/solicitacoes/1/cancelar").with(jwtFor("7", "ALUNO")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void deveRetornarConflictAoCancelarSolicitacaoEmEstadoInvalidoPeloHttp() throws Exception {
        when(solicitacaoService.cancelarSolicitacao(1L, 7L, false))
                .thenThrow(new ConflictException("Aluno só pode cancelar solicitações com status em análise"));

        mockMvc.perform(patch("/solicitacoes/1/cancelar").with(jwtFor("7", "ALUNO")))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void deveBloquearPerfisIncorretosNasRotasDeSolicitacoes() throws Exception {
        mockMvc.perform(get("/solicitacoes").with(jwtFor("7", "ALUNO"))).andExpect(status().isForbidden());
        mockMvc.perform(post("/solicitacoes").with(jwtFor("9", "PROFESSOR")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maquinaId\":1,\"tipo\":\"MECANICA\",\"descricao\":\"Falha\",\"prioridade\":\"MEDIA\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/solicitacoes/minhas").with(jwtFor("9", "PROFESSOR"))).andExpect(status().isForbidden());
    }

    private static Solicitacao solicitacao() {
        return Solicitacao.builder().id(1L).numero("SOL-2026-0001").solicitanteId(7L).maquinaId(1L)
                .tipo(CategoriaTecnica.MECANICA).descricao("Ruído no eixo").prioridade(Prioridade.MEDIA)
                .status(StatusSolicitacao.EM_ANALISE).criadoEm(LocalDateTime.now()).build();
    }
}
