package br.com.passaportedigital.maquina.interno.controller;

import br.com.passaportedigital.maquina.publico.enums.StatusMaquina;
import br.com.passaportedigital.maquina.publico.dto.response.MaquinaResponse;
import br.com.passaportedigital.shared.exception.NotFoundException;
import br.com.passaportedigital.support.AbstractControllerWebTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MaquinaControllerWebTest extends AbstractControllerWebTest {

    @Test
    void deveRetornarUnauthorizedQuandoListarSemAutenticacao() throws Exception {
        mockMvc.perform(get("/maquinas"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().exists("WWW-Authenticate"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"))
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void devePermitirApenasOrigensConfiguradasNoCors() throws Exception {
        mockMvc.perform(get("/maquinas").header("Origin", "http://localhost:3000"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));

        mockMvc.perform(get("/maquinas").header("Origin", "https://malicioso.exemplo"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    void deveRetornarForbiddenQuandoAlunoTentaCadastrarMaquina() throws Exception {
        mockMvc.perform(post("/maquinas")
                        .with(user("aluno").roles("ALUNO"))
                        .contentType("application/json")
                        .content("{\"nome\":\"Torno CNC\"}"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(403));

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

    @Test
    @WithMockUser(roles = "ALUNO")
    void deveExecutarConsultasECadastroEAtualizacaoDeMaquinas() throws Exception {
        MaquinaResponse maquina = maquinaResponse();
        when(maquinaService.findAll()).thenReturn(List.of(maquina));
        when(maquinaService.findById(1L)).thenReturn(maquina);
        when(maquinaService.save(any())).thenReturn(maquina);
        when(maquinaService.update(any(), eq(1L))).thenReturn(maquina);

        mockMvc.perform(get("/maquinas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("MAQ-001"))
                .andExpect(jsonPath("$[0].ultimaManutencaoEm").value("2026-12-02T14:30:00"));
        mockMvc.perform(get("/maquinas/1").with(jwtFor("7", "ALUNO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OPERANDO"))
                .andExpect(jsonPath("$.ultimaManutencaoEm").value("2026-12-02T14:30:00"));
        mockMvc.perform(post("/maquinas").with(jwtFor("9", "PROFESSOR"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"Torno CNC\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(1));
        mockMvc.perform(put("/maquinas/1").with(jwtFor("9", "PROFESSOR"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"Torno CNC\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void deveRetornarNotFoundParaMaquinaInexistente() throws Exception {
        when(maquinaService.findById(999L)).thenThrow(new NotFoundException("Máquina não encontrada"));
        mockMvc.perform(get("/maquinas/999").with(jwtFor("7", "ALUNO")))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void deveExecutarUploadSemAcessarArmazenamentoExterno() throws Exception {
        when(maquinaService.uploadImagem(any())).thenReturn("https://example.test/imagem.jpg");
        MockMultipartFile arquivo = new MockMultipartFile("arquivo", "foto.jpg", "image/jpeg", new byte[]{1, 2, 3});
        mockMvc.perform(multipart("/maquinas/upload").file(arquivo).with(jwtFor("9", "PROFESSOR")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.url").value("https://example.test/imagem.jpg"));
    }

    @Test
    void deveBloquearUploadDeMaquinaParaAluno() throws Exception {
        mockMvc.perform(multipart("/maquinas/upload")
                        .file(new MockMultipartFile("arquivo", "x.jpg", "image/jpeg", new byte[]{1}))
                        .with(jwtFor("7", "ALUNO")))
                .andExpect(status().isForbidden());
    }

    private static MaquinaResponse maquinaResponse() {
        return new MaquinaResponse(1L, "MAQ-001", "Torno CNC", "Máquina de teste", StatusMaquina.OPERANDO, null, LocalDateTime.of(2026, 12, 2, 14, 30));
    }
}
