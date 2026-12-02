package br.com.passaportedigital.solicitacao.interno.controller;

import br.com.passaportedigital.solicitacao.publico.dto.response.AnexoResponse;
import br.com.passaportedigital.support.AbstractControllerWebTest;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AnexoSolicitacaoControllerWebTest extends AbstractControllerWebTest {

    @Test
    void deveExecutarInclusaoEConsultaDeAnexos() throws Exception {
        when(anexoService.anexar(eq(1L), eq(7L), any()))
                .thenReturn(new AnexoResponse(2L, 1L, "https://example.test/anexo.jpg", 128L));
        when(anexoService.listar(1L, 7L, false))
                .thenReturn(List.of(new AnexoResponse(2L, 1L, "https://example.test/anexo.jpg", 128L)));

        MockMultipartFile arquivo = new MockMultipartFile("arquivo", "evidencia.jpg", "image/jpeg", new byte[]{1, 2, 3});
        mockMvc.perform(multipart("/solicitacoes/1/anexos").file(arquivo).with(jwtFor("7", "ALUNO")))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(2));
        mockMvc.perform(get("/solicitacoes/1/anexos").with(jwtFor("7", "ALUNO")))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].tamanhoBytes").value(128));
    }

    @Test
    void deveBloquearProfessorAoAnexarEvidencia() throws Exception {
        mockMvc.perform(multipart("/solicitacoes/1/anexos")
                        .file(new MockMultipartFile("arquivo", "x.jpg", "image/jpeg", new byte[]{1}))
                        .with(jwtFor("9", "PROFESSOR")))
                .andExpect(status().isForbidden());
    }
}
