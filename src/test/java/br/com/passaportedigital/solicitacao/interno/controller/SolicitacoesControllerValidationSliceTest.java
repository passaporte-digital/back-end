package br.com.passaportedigital.solicitacao.interno.controller;

import br.com.passaportedigital.atendimento.publico.AtendimentoContract;
import br.com.passaportedigital.solicitacao.interno.service.SolicitacaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SolicitacoesController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class SolicitacoesControllerValidationSliceTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SolicitacaoService solicitacaoService;

    @MockitoBean
    private AtendimentoContract atendimentoContract;

    @Test
    void deveRetornarBadRequestQuandoPayloadDeSolicitacaoEstaIncompleto() throws Exception {
        mockMvc.perform(post("/solicitacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.maquinaId").exists())
                .andExpect(jsonPath("$.errors.tipo").exists())
                .andExpect(jsonPath("$.errors.descricao").exists())
                .andExpect(jsonPath("$.errors.prioridade").exists())
                .andExpect(jsonPath("$.stackTrace").doesNotExist());

        verifyNoInteractions(solicitacaoService, atendimentoContract);
    }

    @Test
    void deveRetornarBadRequestQuandoDescricaoExcedeDuzentosCaracteres() throws Exception {
        String descricao = "a".repeat(201);
        String payload = """
                {"maquinaId":1,"tipo":"MECANICA","descricao":"%s","prioridade":"MEDIA"}
                """.formatted(descricao);

        mockMvc.perform(post("/solicitacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.descricao").exists())
                .andExpect(jsonPath("$.stackTrace").doesNotExist());

        verifyNoInteractions(solicitacaoService, atendimentoContract);
    }

    @Test
    void deveRetornarBadRequestQuandoEnumDoPayloadTemFormatoInvalido() throws Exception {
        mockMvc.perform(post("/solicitacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maquinaId\":1,\"tipo\":\"INVALIDO\",\"descricao\":\"Falha\",\"prioridade\":\"URGENTISSIMA\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.stackTrace").doesNotExist());

        verifyNoInteractions(solicitacaoService, atendimentoContract);
    }
}
