package br.com.passaportedigital.identidade.interno.security;

import br.com.passaportedigital.identidade.interno.usuario.Perfil;
import br.com.passaportedigital.identidade.interno.usuario.UserAccount;
import br.com.passaportedigital.identidade.interno.usuario.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IdentityUserDetailsServiceTest {

    @Mock
    private UserRepository users;

    @InjectMocks
    private IdentityUserDetailsService userDetailsService;

    @Test
    void loadUserByUsernameNormalizaEmailEMapeiaRole() {
        UserAccount account = new UserAccount("Prof", "prof@exemplo.com", "$2a$hash", new Perfil(1L, "PROFESSOR"));
        when(users.findByEmail("prof@exemplo.com")).thenReturn(Optional.of(account));

        UserDetails details = userDetailsService.loadUserByUsername("  PROF@Exemplo.com ");

        assertThat(details.getUsername()).isEqualTo("prof@exemplo.com");
        assertThat(details.getPassword()).isEqualTo("$2a$hash");
        assertThat(details.getAuthorities())
                .extracting(a -> a.getAuthority())
                .containsExactly("ROLE_PROFESSOR");
    }

    @Test
    void loadUserByUsernameLancaExcecaoQuandoNaoEncontrado() {
        when(users.findByEmail("inexistente@exemplo.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("inexistente@exemplo.com"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}
