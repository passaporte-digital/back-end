package br.com.passaportedigital.identidade.interno.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegistroRequest(
        @NotBlank @Email String email,
        @NotBlank String password,
        @NotBlank String nome,
        Long perfilId
) {}
