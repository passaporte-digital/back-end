package br.com.passaportedigital.identidade.publico.dto.request;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

class RegistroRequestTest {

    @Test
    void contratoPublicoDeRegistroNaoExpoePerfilEscolhidoPeloCliente() {
        var campos = Arrays.stream(RegistroRequest.class.getRecordComponents())
                .map(component -> component.getName())
                .toList();

        assertThat(campos).containsExactly("email", "password", "nome");
        assertThat(campos).doesNotContain("perfilId");
    }
}
