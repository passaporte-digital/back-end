package br.com.passaportedigital.shared.exception;

import org.springframework.http.HttpStatus;

/** Acesso negado para um usuário autenticado sem a permissão necessária. */
public class ForbiddenException extends BusinessException {

    public ForbiddenException(String message) {
        super(HttpStatus.FORBIDDEN, message);
    }
}
