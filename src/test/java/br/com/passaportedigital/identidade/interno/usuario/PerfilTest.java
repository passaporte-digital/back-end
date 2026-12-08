package br.com.passaportedigital.identidade.interno.usuario;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PerfilTest {

    @Test
    void construtorComIdDefineIdentificadorDoPerfil() {
        Perfil perfil = new Perfil(2L);

        assertThat(perfil.getId()).isEqualTo(2L);
    }
}
