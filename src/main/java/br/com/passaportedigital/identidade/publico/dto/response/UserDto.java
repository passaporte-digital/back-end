package br.com.passaportedigital.identidade.publico.dto.response;

import br.com.passaportedigital.identidade.publico.enums.Role;

import java.time.LocalDate;

public record UserDto(
        Long id,
        String email,
        String nome,
        Role role,
        LocalDate criadoEm,
        String urlFoto)
{}
