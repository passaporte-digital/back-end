package br.com.passaportedigital.solicitacao.publico.dto;

import java.time.LocalDateTime;

public record SolicitacaoDto(
        Long id,
        String numero,
        Long solicitanteId,
        Long maquinaId,
        String tipo,
        String descricao,
        String prioridade,
        String status,
        LocalDateTime criadoEm
) {
}
