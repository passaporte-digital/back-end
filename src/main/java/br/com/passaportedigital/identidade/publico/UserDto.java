package br.com.passaportedigital.identidade.publico;

import java.time.LocalDate;

public record UserDto(
        Long id,
        String email,
        String nome,
        Role role,
        LocalDate criadoEm,
        String urlFoto)
{}
