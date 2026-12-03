package br.com.passaportedigital.identidade.publico.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password) {

    /** Evita vazar a senha em logs. */
    @Override
    public String toString() {
        return "LoginRequest[email=" + email + "]";
    }
}
