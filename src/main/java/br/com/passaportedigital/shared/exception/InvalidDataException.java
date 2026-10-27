package br.com.passaportedigital.shared.exception;

import org.springframework.http.HttpStatus;

/** Erro de validação de regra de negócio que deve resultar em HTTP 400. */
public class InvalidDataException extends BusinessException {

    public InvalidDataException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
