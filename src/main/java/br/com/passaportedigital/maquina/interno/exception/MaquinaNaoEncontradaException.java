package br.com.passaportedigital.maquina.interno.exception;

/**
 * Exceção lançada quando uma máquina não é encontrada no sistema.
 */
public class MaquinaNaoEncontradaException extends RuntimeException {

    /**
     * Cria uma nova exceção informando o identificador da máquina não encontrada.
     *
     * @param id identificador da máquina que não foi encontrada
     */
    public MaquinaNaoEncontradaException(Long id) {
        super("Máquina não encontrada com o ID: " + id);
    }
}