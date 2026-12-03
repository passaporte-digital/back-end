package br.com.passaportedigital.support;

import br.com.passaportedigital.atendimento.interno.service.AtendimentoService;
import br.com.passaportedigital.dashboard.interno.service.DashboardService;
import br.com.passaportedigital.identidade.interno.auth.AuthService;
import br.com.passaportedigital.identidade.publico.IdentityContract;
import br.com.passaportedigital.maquina.interno.service.MaquinaService;
import br.com.passaportedigital.solicitacao.interno.service.AnexoSolicitacaoService;
import br.com.passaportedigital.solicitacao.interno.service.SolicitacaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class AbstractControllerWebTest {

    @Autowired
    protected MockMvc mockMvc;

    @MockitoBean protected MaquinaService maquinaService;
    @MockitoBean protected AuthService authService;
    @MockitoBean protected IdentityContract identityContract;
    @MockitoBean protected SolicitacaoService solicitacaoService;
    @MockitoBean protected AnexoSolicitacaoService anexoService;
    @MockitoBean protected AtendimentoService atendimentoService;
    @MockitoBean protected DashboardService dashboardService;

    protected static JwtRequestPostProcessor jwtFor(String subject, String role) {
        return jwt().jwt(token -> token.subject(subject))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }
}
