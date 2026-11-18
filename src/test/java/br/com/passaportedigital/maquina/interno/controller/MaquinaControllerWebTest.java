package br.com.passaportedigital.maquina.interno.controller;

import br.com.passaportedigital.maquina.interno.Service.MaquinaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MaquinaControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MaquinaService maquinaService;

    @Test
    void deveRetornarUnauthorizedQuandoListarSemAutenticacao() throws Exception {
        mockMvc.perform(get("/maquinas"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().exists("WWW-Authenticate"));
    }

    @Test
    void deveRetornarForbiddenQuandoAlunoTentaCadastrarMaquina() throws Exception {
        mockMvc.perform(post("/maquinas")
                        .with(user("aluno").roles("ALUNO"))
                        .contentType("application/json")
                        .content("{\"nome\":\"Torno CNC\"}"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(maquinaService);
    }

    @Test
    void deveRetornarBadRequestQuandoProfessorEnviaNomeEmBranco() throws Exception {
        mockMvc.perform(post("/maquinas")
                        .with(user("professor").roles("PROFESSOR"))
                        .contentType("application/json")
                        .content("{\"nome\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.nome").exists());

        verifyNoInteractions(maquinaService);
    }
}
