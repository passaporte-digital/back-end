package br.com.passaportedigital.maquina.interno.controller;

import br.com.passaportedigital.atendimento.interno.service.AtendimentoService;
import br.com.passaportedigital.atendimento.publico.STATUS_ATENDIMENTO;
import br.com.passaportedigital.atendimento.publico.dto.response.AtendimentoResponse;
import br.com.passaportedigital.dashboard.interno.service.DashboardService;
import br.com.passaportedigital.dashboard.publico.dto.DashboardDto;
import br.com.passaportedigital.dashboard.publico.dto.MaquinasDashboardDto;
import br.com.passaportedigital.dashboard.publico.dto.SolicitacoesDashboardDto;
import br.com.passaportedigital.identidade.interno.auth.AuthService;
import br.com.passaportedigital.identidade.interno.auth.LoginRequest;
import br.com.passaportedigital.identidade.interno.auth.RegistroRequest;
import br.com.passaportedigital.identidade.interno.auth.TokenResponse;
import br.com.passaportedigital.identidade.publico.IdentityContract;
import br.com.passaportedigital.identidade.publico.Role;
import br.com.passaportedigital.identidade.publico.UserDto;
import br.com.passaportedigital.maquina.interno.Service.MaquinaService;
import br.com.passaportedigital.maquina.publico.STATUS_MAQUINA;
import br.com.passaportedigital.maquina.publico.dto.response.MaquinaResponse;
import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.interno.service.AnexoSolicitacaoService;
import br.com.passaportedigital.solicitacao.interno.service.SolicitacaoService;
import br.com.passaportedigital.solicitacao.publico.CATEGORIA_TECNICA;
import br.com.passaportedigital.solicitacao.publico.PRIORIDADE;
import br.com.passaportedigital.solicitacao.publico.STATUS_SOLICITACAO;
import br.com.passaportedigital.solicitacao.publico.response.AnexoResponse;
import br.com.passaportedigital.solicitacao.publico.response.SolicitacaoResponse;
import br.com.passaportedigital.atendimento.publico.dto.response.CategoriaDto;
import br.com.passaportedigital.solicitacao.publico.response.SolicitacaoMensalDto;
import br.com.passaportedigital.atendimento.publico.dto.request.AtendimentoRequest;
import br.com.passaportedigital.atendimento.publico.dto.request.EncaminharSolicitacaoRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

    @MockitoBean private AuthService authService;
    @MockitoBean private IdentityContract identityContract;
    @MockitoBean private SolicitacaoService solicitacaoService;
    @MockitoBean private AnexoSolicitacaoService anexoService;
    @MockitoBean private AtendimentoService atendimentoService;
    @MockitoBean private DashboardService dashboardService;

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
    void deveExecutarLoginERegistroPelosEndpointsPublicos() throws Exception {
        when(authService.login(any(LoginRequest.class))).thenReturn(TokenResponse.bearer("token-falso", 1800));
        when(authService.registro(any(RegistroRequest.class)))
                .thenReturn(new UserDto(7L, "aluno@example.test", "Aluno Teste", Role.ALUNO, LocalDate.now(), null));

        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"aluno@example.test\",\"password\":\"SenhaTeste123!\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tokenType").value("Bearer"));
        mockMvc.perform(post("/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Aluno Teste\",\"email\":\"aluno@example.test\",\"password\":\"SenhaTeste123!\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("ALUNO"));
    }

    @Test
    void deveRetornarDadosDoUsuarioAutenticado() throws Exception {
        when(identityContract.findById(7L)).thenReturn(Optional.of(
                new UserDto(7L, "aluno@example.test", "Aluno Teste", Role.ALUNO, LocalDate.now(), null)));
        mockMvc.perform(get("/users/me").with(jwtFor("7", "ALUNO")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(7));
    }

    @Test
    @WithMockUser(roles = "ALUNO")
    void deveExecutarConsultasECadastroEAtualizacaoDeMaquinas() throws Exception {
        MaquinaResponse maquina = maquinaResponse();
        when(maquinaService.findALl()).thenReturn(List.of(maquina));
        when(maquinaService.findById(1L)).thenReturn(maquina);
        when(maquinaService.save(any())).thenReturn(maquina);
        when(maquinaService.update(any(), eq(1L))).thenReturn(maquina);

        mockMvc.perform(get("/maquinas"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].codigo").value("MAQ-001"));
        mockMvc.perform(get("/maquinas/1").with(jwtFor("7", "ALUNO")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("OPERANDO"));
        mockMvc.perform(post("/maquinas").with(jwtFor("9", "PROFESSOR"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"Torno CNC\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(1));
        mockMvc.perform(put("/maquinas/1").with(jwtFor("9", "PROFESSOR"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"Torno CNC\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void deveRetornarNotFoundParaMaquinaInexistente() throws Exception {
        when(maquinaService.findById(999L)).thenThrow(new br.com.passaportedigital.shared.exception.NotFoundException("Máquina não encontrada"));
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
    void deveExecutarFluxosDeSolicitacoes() throws Exception {
        Solicitacao s = solicitacao();
        SolicitacaoResponse response = SolicitacaoResponse.from(s);
        when(solicitacaoService.registrar(eq(7L), eq(1L), eq(CATEGORIA_TECNICA.MECANICA), eq("Ruído no eixo"), eq(PRIORIDADE.MEDIA))).thenReturn(s);
        when(solicitacaoService.encaminharSolicitacao(1L, PRIORIDADE.ALTA)).thenReturn(s);
        when(solicitacaoService.listarTodas()).thenReturn(List.of(s));
        when(solicitacaoService.listarPorSolicitante(7L)).thenReturn(List.of(s));
        when(atendimentoService.findNomeResponsavelMaisRecentePorSolicitacaoId(1L)).thenReturn(Optional.empty());
        when(atendimentoService.findNomesResponsaveisMaisRecentesPorSolicitacaoIds(List.of(1L)))
                .thenReturn(java.util.Map.of(1L, "Prof. Carlos"));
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
        s.setStatus(STATUS_SOLICITACAO.CANCELADO);
        SolicitacaoResponse response = SolicitacaoResponse.from(s);
        when(solicitacaoService.cancelarSolicitacao(1L, 7L, false)).thenReturn(s);
        when(atendimentoService.findNomeResponsavelMaisRecentePorSolicitacaoId(1L)).thenReturn(Optional.empty());
        when(solicitacaoService.toResponse(eq(s), any())).thenReturn(response);

        mockMvc.perform(patch("/solicitacoes/1/cancelar").with(jwtFor("7", "ALUNO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADO"));

        org.mockito.Mockito.verify(solicitacaoService).cancelarSolicitacao(1L, 7L, false);
    }

    @Test
    void deveRetornarForbiddenAoCancelarSolicitacaoDeOutroAlunoPeloHttp() throws Exception {
        when(solicitacaoService.cancelarSolicitacao(1L, 7L, false))
                .thenThrow(new br.com.passaportedigital.shared.exception.ForbiddenException(
                        "Você só pode cancelar suas próprias solicitações"));

        mockMvc.perform(patch("/solicitacoes/1/cancelar").with(jwtFor("7", "ALUNO")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void deveRetornarConflictAoCancelarSolicitacaoEmEstadoInvalidoPeloHttp() throws Exception {
        when(solicitacaoService.cancelarSolicitacao(1L, 7L, false))
                .thenThrow(new br.com.passaportedigital.shared.exception.ConflictException(
                        "Aluno só pode cancelar solicitações com status em análise"));

        mockMvc.perform(patch("/solicitacoes/1/cancelar").with(jwtFor("7", "ALUNO")))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void deveExecutarInclusaoEConsultaDeAnexos() throws Exception {
        when(anexoService.anexar(eq(1L), eq(7L), any())).thenReturn(new AnexoResponse(2L, 1L, "https://example.test/anexo.jpg", 128L));
        when(anexoService.listar(1L, 7L, false)).thenReturn(List.of(new AnexoResponse(2L, 1L, "https://example.test/anexo.jpg", 128L)));
        MockMultipartFile arquivo = new MockMultipartFile("arquivo", "evidencia.jpg", "image/jpeg", new byte[]{1, 2, 3});
        mockMvc.perform(multipart("/solicitacoes/1/anexos").file(arquivo).with(jwtFor("7", "ALUNO")))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(2));
        mockMvc.perform(get("/solicitacoes/1/anexos").with(jwtFor("7", "ALUNO")))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].tamanhoBytes").value(128));
    }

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
    void deveRetornarDashboardParaProfessor() throws Exception {
        when(dashboardService.obterDadosDashboard()).thenReturn(new DashboardDto(
                new SolicitacoesDashboardDto(1, 1, 0, 0), new MaquinasDashboardDto(0, 1, 0),
                List.of(new SolicitacaoMensalDto(2026, 11, 1)), List.of(new CategoriaDto(CATEGORIA_TECNICA.MECANICA, 1))));
        mockMvc.perform(get("/dashboard").with(jwtFor("9", "PROFESSOR")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.solicitacoes.total").value(1));
    }

    @Test
    void deveBloquearPerfisIncorretosNasRotasProtegidas() throws Exception {
        mockMvc.perform(get("/solicitacoes").with(jwtFor("7", "ALUNO"))).andExpect(status().isForbidden());
        mockMvc.perform(get("/atendimentos").with(jwtFor("7", "ALUNO"))).andExpect(status().isForbidden());
        mockMvc.perform(get("/dashboard").with(jwtFor("7", "ALUNO"))).andExpect(status().isForbidden());
        mockMvc.perform(post("/atendimentos").with(jwtFor("7", "ALUNO")).contentType(MediaType.APPLICATION_JSON)
                .content("{\"solicitacaoId\":1,\"nomeResponsavel\":\"Técnico\",\"prioridade\":\"MEDIA\",\"categoriaTecnica\":\"MECANICA\",\"status\":\"EM_ANDAMENTO\",\"parecerTecnico\":\"Inspeção\",\"acoesPreventivas\":\"Revisar\",\"acoesCorretivas\":\"Ajustar\",\"statusMaquina\":\"EM_MANUTENCAO\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/solicitacoes").with(jwtFor("9", "PROFESSOR")).contentType(MediaType.APPLICATION_JSON)
                .content("{\"maquinaId\":1,\"tipo\":\"MECANICA\",\"descricao\":\"Falha\",\"prioridade\":\"MEDIA\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/solicitacoes/minhas").with(jwtFor("9", "PROFESSOR"))).andExpect(status().isForbidden());
        mockMvc.perform(multipart("/solicitacoes/1/anexos").file(new MockMultipartFile("arquivo", "x.jpg", "image/jpeg", new byte[]{1}))
                .with(jwtFor("9", "PROFESSOR"))).andExpect(status().isForbidden());
        mockMvc.perform(multipart("/maquinas/upload").file(new MockMultipartFile("arquivo", "x.jpg", "image/jpeg", new byte[]{1}))
                .with(jwtFor("7", "ALUNO"))).andExpect(status().isForbidden());
    }

    @Test
    void deveRetornarNotFoundQuandoAtendimentoNaoExistir() throws Exception {
        when(atendimentoService.buscarPorId(999L))
                .thenThrow(new br.com.passaportedigital.shared.exception.NotFoundException("Atendimento não encontrado"));
        mockMvc.perform(get("/atendimentos/999").with(jwtFor("9", "PROFESSOR")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    private static JwtRequestPostProcessor jwtFor(String subject, String role) {
        return jwt().jwt(token -> token.subject(subject))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    private static MaquinaResponse maquinaResponse() {
        return new MaquinaResponse(1L, "MAQ-001", "Torno CNC", "Máquina de teste", STATUS_MAQUINA.OPERANDO, null);
    }

    private static Solicitacao solicitacao() {
        return Solicitacao.builder().id(1L).numero("SOL-2026-0001").solicitanteId(7L).maquinaId(1L)
                .tipo(CATEGORIA_TECNICA.MECANICA).descricao("Ruído no eixo").prioridade(PRIORIDADE.MEDIA)
                .status(STATUS_SOLICITACAO.EM_ANALISE).criadoEm(LocalDateTime.now()).build();
    }

    private static AtendimentoResponse atendimentoResponse() {
        return new AtendimentoResponse(1L, 1L, 9L, LocalDateTime.now(), null, "Técnico Teste", PRIORIDADE.MEDIA,
                CATEGORIA_TECNICA.MECANICA, STATUS_ATENDIMENTO.EM_ANDAMENTO, "Inspeção inicial",
                "Revisar mensalmente", "Ajustar componente", STATUS_MAQUINA.EM_MANUTENCAO);
    }
}
