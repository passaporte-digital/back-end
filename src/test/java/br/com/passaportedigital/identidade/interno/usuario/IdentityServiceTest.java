package br.com.passaportedigital.identidade.interno.usuario;

import br.com.passaportedigital.identidade.publico.enums.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IdentityServiceTest {

    @Mock
    private UserRepository users;

    @InjectMocks
    private IdentityService identityService;

    @Test
    void findByIdRetornaDtoPublicoQuandoUsuarioExiste() {
        UserAccount account = new UserAccount("João", "joao@exemplo.com", "hash", new Perfil(2L, "ALUNO"));
        account.setId(5L);
        account.setCriadoEm(LocalDate.of(2026, 11, 1));
        account.setUrlFoto("https://cdn.exemplo/joao.jpg");
        when(users.findById(5L)).thenReturn(Optional.of(account));

        var resultado = identityService.findById(5L);

        assertThat(resultado).isPresent();
        assertThat(resultado.get().id()).isEqualTo(5L);
        assertThat(resultado.get().email()).isEqualTo("joao@exemplo.com");
        assertThat(resultado.get().role()).isEqualTo(Role.ALUNO);
        assertThat(resultado.get().urlFoto()).isEqualTo("https://cdn.exemplo/joao.jpg");
    }

    @Test
    void existsByEmailNormalizaAntesDeConsultar() {
        when(users.existsByEmail("aluno@exemplo.com")).thenReturn(true);

        boolean existe = identityService.existsByEmail("  ALUNO@Exemplo.Com ");

        assertThat(existe).isTrue();
        verify(users).existsByEmail("aluno@exemplo.com");
    }
}
