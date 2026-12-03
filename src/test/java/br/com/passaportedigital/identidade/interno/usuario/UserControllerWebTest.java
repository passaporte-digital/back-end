package br.com.passaportedigital.identidade.interno.usuario;

import br.com.passaportedigital.identidade.publico.enums.Role;
import br.com.passaportedigital.identidade.publico.dto.response.UserDto;
import br.com.passaportedigital.support.AbstractControllerWebTest;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserControllerWebTest extends AbstractControllerWebTest {

    @Test
    void deveRetornarDadosDoUsuarioAutenticado() throws Exception {
        when(identityContract.findById(7L)).thenReturn(Optional.of(
                new UserDto(7L, "aluno@example.test", "Aluno Teste", Role.ALUNO, LocalDate.now(), null)));

        mockMvc.perform(get("/users/me").with(jwtFor("7", "ALUNO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void deveRetornarNotFoundQuandoUsuarioDoTokenNaoExistir() throws Exception {
        when(identityContract.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/users/me").with(jwtFor("999", "ALUNO")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
