package br.com.passaportedigital.maquina.publico.dto.request;

public record MaquinaRequest(
        String nome,
        String descricao,
        String urlFoto
) {}
