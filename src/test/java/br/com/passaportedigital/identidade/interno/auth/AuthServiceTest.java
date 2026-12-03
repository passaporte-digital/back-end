package br.com.passaportedigital.identidade.interno.auth;

import br.com.passaportedigital.identidade.publico.dto.request.LoginRequest;
import br.com.passaportedigital.identidade.publico.dto.request.RegistroRequest;
import br.com.passaportedigital.identidade.publico.dto.response.TokenResponse;
import br.com.passaportedigital.identidade.interno.usuario.Perfil;
import br.com.passaportedigital.identidade.interno.usuario.UserAccount;
import br.com.passaportedigital.identidade.interno.usuario.UserRepository;
import br.com.passaportedigital.identidade.interno.usuario.PerfilRepository;
import br.com.passaportedigital.identidade.publico.enums.Role;
import br.com.passaportedigital.shared.exception.ConflictException;
import br.com.passaportedigital.shared.exception.NotFoundException;
import br.com.passaportedigital.shared.exception.UnauthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock AuthenticationManager authenticationManager;
    @Mock UserRepository users;
    @Mock PerfilRepository perfis;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtTokenService tokens;

    @InjectMocks AuthService authService;

    Perfil perfilAluno;

    @BeforeEach
    void setUp() {
        perfilAluno = new Perfil(2L, "ALUNO");
    }

    @Test
    void registroCadastraUsuarioComSenhaHashadaEPerfilAlunoPadrao() {
        RegistroRequest request = new RegistroRequest("Aluno.Teste@exemplo.com", "123456", "Aluno Teste");

        when(users.existsByEmail("aluno.teste@exemplo.com")).thenReturn(false);
        when(perfis.findById(Role.ALUNO.getId())).thenReturn(Optional.of(perfilAluno));
        when(passwordEncoder.encode("123456")).thenReturn("bcrypt-hashed");
        when(users.save(any(UserAccount.class))).thenAnswer(invocation -> {
            UserAccount u = invocation.getArgument(0);
            u.setId(10L);
            return u;
        });

        var resultado = authService.registro(request);

        assertThat(resultado.email()).isEqualTo("aluno.teste@exemplo.com");
        assertThat(resultado.role()).isEqualTo(Role.ALUNO);

        ArgumentCaptor<UserAccount> captor = ArgumentCaptor.forClass(UserAccount.class);
        verify(users).save(captor.capture());
        UserAccount salvo = captor.getValue();
        assertThat(salvo.getEmail()).isEqualTo("aluno.teste@exemplo.com");
        assertThat(salvo.getNome()).isEqualTo("Aluno Teste");
        assertThat(salvo.getPasswordHash()).isEqualTo("bcrypt-hashed");
        assertThat(salvo.getPerfil().getId()).isEqualTo(2L);

        verify(passwordEncoder).encode("123456");
        verify(users).existsByEmail("aluno.teste@exemplo.com");
        verifyNoInteractions(tokens);
    }

    @Test
    void registroRejeitaEmailDuplicado() {
        RegistroRequest request = new RegistroRequest("a@ex.com", "senha", "Nome");
        when(users.existsByEmail("a@ex.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.registro(request))
                .isInstanceOf(ConflictException.class);

        verify(users, org.mockito.Mockito.never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void registroRejeitaPerfilAlunoInexistente() {
        RegistroRequest request = new RegistroRequest("a@ex.com", "senha", "Nome");
        when(users.existsByEmail("a@ex.com")).thenReturn(false);
        when(perfis.findById(Role.ALUNO.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.registro(request))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void loginComCredenciaisInvalidasLanca401() {
        LoginRequest login = new LoginRequest("aluno@ex.com", "senhaErrada");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("credenciais invalidas"));

        assertThatThrownBy(() -> authService.login(login))
                .isInstanceOf(UnauthorizedException.class);
    }
}
