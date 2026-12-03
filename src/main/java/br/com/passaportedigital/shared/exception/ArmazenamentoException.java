package br.com.passaportedigital.shared.exception;

import org.springframework.http.HttpStatus;

/** Falha ao guardar um arquivo no serviço externo de armazenamento (HTTP 502). */
public class ArmazenamentoException extends BusinessException {

    public ArmazenamentoException(String message) {
        super(HttpStatus.BAD_GATEWAY, message);
    }
}
