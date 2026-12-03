package br.com.passaportedigital.solicitacao.publico.dto.response;

import br.com.passaportedigital.solicitacao.interno.entity.AnexoSolicitacao;

public record AnexoResponse(
        Long id,
        Long solicitacaoId,
        String url,
        Long tamanhoBytes
) {

    public static AnexoResponse from(AnexoSolicitacao anexo) {
        return new AnexoResponse(
                anexo.getId(),
                anexo.getSolicitacaoId(),
                anexo.getUrlArquivo(),
                anexo.getTamanhoBytes()
        );
    }
}
