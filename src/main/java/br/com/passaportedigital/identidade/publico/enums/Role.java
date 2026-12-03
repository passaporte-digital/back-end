package br.com.passaportedigital.identidade.publico.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum Role {
    PROFESSOR(1L),
    ALUNO(2L);

    private final Long id;

    public static Role fromId(Long id) {
        if (id == null) {
            return null;
        }
        return Arrays.stream(values())
                .filter(r -> r.id.equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Perfil desconhecido para o id: " + id));
    }
}
