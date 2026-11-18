package br.com.passaportedigital.maquina.interno.controller;

import br.com.passaportedigital.maquina.interno.Service.MaquinaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MaquinaController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class MaquinaControllerValidationSliceTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MaquinaService maquinaService;

    @Test
    @WithMockUser(roles = "PROFESSOR")
    void deveRetornarBadRequestQuandoCadastroRecebeNomeNulo() throws Exception {
        mockMvc.perform(post("/maquinas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":null}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.nome").exists())
                .andExpect(jsonPath("$.stackTrace").doesNotExist())
                .andExpect(jsonPath("$.exception").doesNotExist());

        verifyNoInteractions(maquinaService);
    }

    @Test
    @WithMockUser(roles = "PROFESSOR")
    void deveRetornarBadRequestQuandoAtualizacaoUltrapassaLimitesDosCampos() throws Exception {
        String nomeLongo = "N".repeat(101);
        String descricaoLonga = "D".repeat(501);

        mockMvc.perform(put("/maquinas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"" + nomeLongo + "\",\"descricao\":\"" + descricaoLonga + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.nome").exists())
                .andExpect(jsonPath("$.errors.descricao").exists());

        verifyNoInteractions(maquinaService);
    }
}
