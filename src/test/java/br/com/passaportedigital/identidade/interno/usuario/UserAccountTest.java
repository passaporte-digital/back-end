package br.com.passaportedigital.identidade.interno.usuario;

import br.com.passaportedigital.identidade.publico.enums.Role;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserAccountTest {

    @Test
    void getRoleRetornaNullQuandoPerfilForNulo() {
        UserAccount account = new UserAccount(
                "Aluno", "aluno@email.com", "hash", null
        );

        assertThat(account.getRole()).isNull();
    }

    @Test
    void getRoleRetornaNullQuandoIdDoPerfilForNulo() {
        UserAccount account = new UserAccount(
                "Aluno", "aluno@email.com", "hash",
                new Perfil(null, "ALUNO")
        );

        assertThat(account.getRole()).isNull();
    }

    @Test
    void getRoleRetornaAlunoQuandoPerfilForAluno() {
        UserAccount account = new UserAccount(
                "Aluno", "aluno@email.com", "hash",
                new Perfil(2L, "ALUNO")
        );

        assertThat(account.getRole()).isEqualTo(Role.ALUNO);
    }

    @Test
    void getRoleRetornaProfessorQuandoPerfilForProfessor() {
        UserAccount account = new UserAccount(
                "Professor", "professor@email.com", "hash",
                new Perfil(1L, "PROFESSOR")
        );

        assertThat(account.getRole()).isEqualTo(Role.PROFESSOR);
    }

    @Test
    void getRoleLancaExcecaoQuandoIdDoPerfilForDesconhecido() {
        UserAccount account = new UserAccount(
                "Aluno", "aluno@email.com", "hash",
                new Perfil(99L, "DESCONHECIDO")
        );

        assertThatThrownBy(account::getRole)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Perfil desconhecido");
    }

    @Test
    void setRoleDefinePerfilComoNuloQuandoRoleForNula() {
        UserAccount account = new UserAccount(
                "Aluno", "aluno@email.com", "hash",
                new Perfil(2L, "ALUNO")
        );

        account.setRole(null);

        assertThat(account.getPerfil()).isNull();
    }

    @Test
    void setRoleDefinePerfilDeProfessor() {
        UserAccount account = new UserAccount(
                "Professor", "professor@email.com", "hash", null
        );

        account.setRole(Role.PROFESSOR);

        assertThat(account.getPerfil()).isNotNull();
        assertThat(account.getPerfil().getId()).isEqualTo(1L);
        assertThat(account.getPerfil().getNome()).isEqualTo("PROFESSOR");
    }

    @Test
    void setRoleDefinePerfilDeAluno() {
        UserAccount account = new UserAccount(
                "Aluno", "aluno@email.com", "hash", null
        );

        account.setRole(Role.ALUNO);

        assertThat(account.getPerfil()).isNotNull();
        assertThat(account.getPerfil().getId()).isEqualTo(2L);
        assertThat(account.getPerfil().getNome()).isEqualTo("ALUNO");
    }

    @Test
    void prePersistDefineDataQuandoCriadoEmForNulo() {
        UserAccount account = new UserAccount(
                "Aluno", "aluno@email.com", "hash", null
        );

        account.prePersist();

        assertThat(account.getCriadoEm()).isEqualTo(LocalDate.now());
    }

    @Test
    void prePersistMantemDataJaDefinida() {
        UserAccount account = new UserAccount(
                "Aluno", "aluno@email.com", "hash", null
        );

        LocalDate dataOriginal = LocalDate.of(2026, 11, 1);
        account.setCriadoEm(dataOriginal);

        account.prePersist();

        assertThat(account.getCriadoEm()).isEqualTo(dataOriginal);
    }
}
