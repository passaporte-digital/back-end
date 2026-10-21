package br.com.passaportedigital.maquina.publico.dto.response;

public record MaquinaResponse(
        Long id,
        String codigo,
        String nome,
        String descricao,
        String status,
        String urlFoto
) {}
