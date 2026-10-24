package br.com.passaportedigital.maquina.interno.exception;

import br.com.passaportedigital.shared.exception.ConflictException;

/**
 * Exceção lançada quando um identificador de máquina já está em uso.
 */
public class IdentificadorDuplicadoException
        extends ConflictException {

    /**
     * Cria uma nova exceção informando o identificador duplicado.
     *
     * @param identificador código da máquina que já está em uso
     */
    public IdentificadorDuplicadoException(String identificador) {
        super("O identificador '" + identificador
                + "' já está sendo utilizado.");
    }
}