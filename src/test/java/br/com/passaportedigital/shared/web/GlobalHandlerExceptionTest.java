package br.com.passaportedigital.shared.web;

import br.com.passaportedigital.shared.exception.ConflictException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class GlobalHandlerExceptionTest {

    private MockMvc mockMvc;

    @BeforeEach
    void configurarMockMvcComTratamentoGlobal() {
        mockMvc = standaloneSetup(new EndpointDeTeste())
                .setControllerAdvice(new GlobalHandlerException())
                .build();
    }

    @Test
    void deveConverterExcecaoDeNegocioEmProblemDetailSemStackTrace() throws Exception {
        mockMvc.perform(get("/teste/negocio"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Conflict"))
                .andExpect(jsonPath("$.detail").value("Solicitação já processada"))
                .andExpect(jsonPath("$.stackTrace").doesNotExist())
                .andExpect(jsonPath("$.exception").doesNotExist());
    }

    @Test
    void deveOcultarDetalhesDeViolacaoDeIntegridadeDoBanco() throws Exception {
        mockMvc.perform(get("/teste/persistencia"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value(
                        "Os dados informados conflitam com um registro existente"))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("constraint usuarios_email"))))
                .andExpect(jsonPath("$.stackTrace").doesNotExist());
    }

    @Test
    void deveRetornarErrosDeValidacaoSemExporExcecaoInterna() throws Exception {
        mockMvc.perform(post("/teste/validacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\" \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Dados inválidos"))
                .andExpect(jsonPath("$.errors.nome").exists())
                .andExpect(jsonPath("$.stackTrace").doesNotExist())
                .andExpect(jsonPath("$.exception").doesNotExist());
    }

    @Test
    void deveConverterExcecaoDeAutenticacaoEmProblemDetailSemVazarDetalhes() throws Exception {
        mockMvc.perform(get("/teste/autenticacao"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value("Unauthorized"))
                .andExpect(jsonPath("$.detail").value("Autenticação necessária ou token inválido"))
                .andExpect(jsonPath("$.stackTrace").doesNotExist());
    }

    @Test
    void deveConverterExcecaoDeAcessoNegadoEmProblemDetailSemVazarDetalhes() throws Exception {
        mockMvc.perform(get("/teste/acesso-negado"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.title").value("Forbidden"))
                .andExpect(jsonPath("$.detail").value("Você não tem permissão para acessar este recurso"))
                .andExpect(jsonPath("$.stackTrace").doesNotExist());
    }

    @RestController
    static class EndpointDeTeste {

        @GetMapping("/teste/negocio")
        void lancarConflitoDeNegocio() {
            throw new ConflictException("Solicitação já processada");
        }

        @GetMapping("/teste/persistencia")
        void lancarViolacaoDeIntegridade() {
            throw new DataIntegrityViolationException("constraint usuarios_email: private database detail");
        }

        @GetMapping("/teste/autenticacao")
        void lancarErroAutenticacao() {
            throw new BadCredentialsException("detalhe interno do provedor");
        }

        @GetMapping("/teste/acesso-negado")
        void lancarAcessoNegado() {
            throw new AccessDeniedException("detalhe interno de permissao");
        }

        @PostMapping("/teste/validacao")
        void validarPayload(@Valid @RequestBody Payload payload) {
        }
    }

    record Payload(@NotBlank String nome) {
    }
}
