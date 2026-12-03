package br.com.passaportedigital.identidade.interno.auth;

import br.com.passaportedigital.identidade.publico.dto.request.LoginRequest;
import br.com.passaportedigital.identidade.publico.dto.request.RegistroRequest;
import br.com.passaportedigital.identidade.publico.dto.response.TokenResponse;
import br.com.passaportedigital.identidade.publico.enums.Role;
import br.com.passaportedigital.identidade.publico.dto.response.UserDto;
import br.com.passaportedigital.support.AbstractControllerWebTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerWebTest extends AbstractControllerWebTest {

    @Test
    void deveExecutarLoginERegistroPelosEndpointsPublicos() throws Exception {
        when(authService.login(any(LoginRequest.class))).thenReturn(TokenResponse.bearer("token-falso", 1800));
        when(authService.registro(any(RegistroRequest.class)))
                .thenReturn(new UserDto(7L, "aluno@example.test", "Aluno Teste", Role.ALUNO, LocalDate.now(), null));

        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"aluno@example.test\",\"password\":\"SenhaTeste123!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"));

        mockMvc.perform(post("/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Aluno Teste\",\"email\":\"aluno@example.test\",\"password\":\"SenhaTeste123!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ALUNO"));
    }
}
