package br.com.passaportedigital.atendimento.interno.controller;

import br.com.passaportedigital.atendimento.publico.enums.StatusAtendimento;
import br.com.passaportedigital.atendimento.publico.dto.request.AtendimentoRequest;
import br.com.passaportedigital.atendimento.publico.dto.request.EncaminharSolicitacaoRequest;
import br.com.passaportedigital.atendimento.publico.dto.response.AtendimentoResponse;
import br.com.passaportedigital.maquina.publico.enums.StatusMaquina;
import br.com.passaportedigital.shared.exception.NotFoundException;
import br.com.passaportedigital.solicitacao.publico.enums.CategoriaTecnica;
import br.com.passaportedigital.solicitacao.publico.enums.Prioridade;
import br.com.passaportedigital.support.AbstractControllerWebTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AtendimentoControllerWebTest extends AbstractControllerWebTest {

    @Test
    void deveExecutarOperacoesDeAtendimento() throws Exception {
        AtendimentoResponse response = atendimentoResponse();
        when(atendimentoService.encaminhar(any(EncaminharSolicitacaoRequest.class), eq(9L))).thenReturn(response);
        when(atendimentoService.criar(any(AtendimentoRequest.class), eq(9L))).thenReturn(response);
        when(atendimentoService.listarTodos()).thenReturn(List.of(response));
        when(atendimentoService.buscarPorId(1L)).thenReturn(response);
        when(atendimentoService.atualizar(eq(1L), any(AtendimentoRequest.class))).thenReturn(response);

        String payload = "{\"solicitacaoId\":1,\"nomeResponsavel\":\"Técnico Teste\",\"prioridade\":\"MEDIA\",\"categoriaTecnica\":\"MECANICA\",\"status\":\"EM_ANDAMENTO\",\"parecerTecnico\":\"Inspeção inicial\",\"acoesPreventivas\":\"Revisar mensalmente\",\"acoesCorretivas\":\"Ajustar componente\",\"statusMaquina\":\"EM_MANUTENCAO\"}";
        mockMvc.perform(post("/atendimentos/encaminhar").with(jwtFor("9", "PROFESSOR")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"solicitacaoId\":1,\"prioridade\":\"ALTA\",\"categoriaTecnica\":\"MECANICA\",\"nomeResponsavel\":\"Técnico Teste\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/atendimentos").with(jwtFor("9", "PROFESSOR")).contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/atendimentos").with(jwtFor("9", "PROFESSOR")))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(1));
        mockMvc.perform(get("/atendimentos/1").with(jwtFor("9", "PROFESSOR")))
                .andExpect(status().isOk());
        mockMvc.perform(put("/atendimentos/1").with(jwtFor("9", "PROFESSOR")).contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isOk());
    }

    @Test
    void deveBloquearAlunoNasRotasDeAtendimento() throws Exception {
        mockMvc.perform(get("/atendimentos").with(jwtFor("7", "ALUNO"))).andExpect(status().isForbidden());
        mockMvc.perform(post("/atendimentos").with(jwtFor("7", "ALUNO")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"solicitacaoId\":1,\"nomeResponsavel\":\"Técnico\",\"prioridade\":\"MEDIA\",\"categoriaTecnica\":\"MECANICA\",\"status\":\"EM_ANDAMENTO\",\"parecerTecnico\":\"Inspeção\",\"acoesPreventivas\":\"Revisar\",\"acoesCorretivas\":\"Ajustar\",\"statusMaquina\":\"EM_MANUTENCAO\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveRetornarNotFoundQuandoAtendimentoNaoExistir() throws Exception {
        when(atendimentoService.buscarPorId(999L))
                .thenThrow(new NotFoundException("Atendimento não encontrado"));
        mockMvc.perform(get("/atendimentos/999").with(jwtFor("9", "PROFESSOR")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    private static AtendimentoResponse atendimentoResponse() {
        return new AtendimentoResponse(1L, 1L, 9L, LocalDateTime.now(), null, "Técnico Teste", Prioridade.MEDIA,
                CategoriaTecnica.MECANICA, StatusAtendimento.EM_ANDAMENTO, "Inspeção inicial",
                "Revisar mensalmente", "Ajustar componente", StatusMaquina.EM_MANUTENCAO);
    }
}
