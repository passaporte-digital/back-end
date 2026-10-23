package br.com.passaportedigital.maquina.interno.exception;

public class MaquinaNaoEncontradaException extends RuntimeException {

    public MaquinaNaoEncontradaException(Long id) {
        super("Máquina não encontrada com o ID: " + id);
    }
}
