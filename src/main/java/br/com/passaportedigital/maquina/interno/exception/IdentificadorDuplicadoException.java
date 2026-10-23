package br.com.passaportedigital.maquina.interno.exception;

public class IdentificadorDuplicadoException
        extends RuntimeException {

    public IdentificadorDuplicadoException(String identificador) {
        super("O identificador '" + identificador
                + "' já está sendo utilizado.");
    }
}
