package br.com.passaportedigital.solicitacao.interno.mapper;

import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.publico.CATEGORIA_TECNICA;
import br.com.passaportedigital.solicitacao.publico.PRIORIDADE;
import br.com.passaportedigital.solicitacao.publico.STATUS_SOLICITACAO;
import br.com.passaportedigital.solicitacao.publico.request.RegistrarSolicitacaoRequest;
import br.com.passaportedigital.solicitacao.publico.response.SolicitacaoResponse;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Mapper responsável pela conversão entre entidades e DTOs no módulo de Solicitação.
 */
@Component
public class SolicitacaoMapper {

    /**
     * Converte os dados de criação em uma entidade Solicitacao inicial.
     */
    public Solicitacao toEntity(
            Long solicitanteId,
            Long maquinaId,
            CATEGORIA_TECNICA tipo,
            String descricao,
            PRIORIDADE prioridade,
            String numeroProvisorio,
            LocalDateTime criadoEm) {
        return Solicitacao.builder()
                .solicitanteId(solicitanteId)
                .maquinaId(maquinaId)
                .tipo(tipo)
                .descricao(descricao)
                .prioridade(prioridade)
                .status(STATUS_SOLICITACAO.EM_ANALISE)
                .criadoEm(criadoEm)
                .numero(numeroProvisorio)
                .build();
    }

    /**
     * Sobrecarga conveniente para converter a partir do DTO de request.
     */
    public Solicitacao toEntity(
            RegistrarSolicitacaoRequest request,
            Long solicitanteId,
            String numeroProvisorio,
            LocalDateTime criadoEm) {
        return toEntity(
                solicitanteId,
                request.maquinaId(),
                request.tipo(),
                request.descricao(),
                request.prioridade(),
                numeroProvisorio,
                criadoEm
        );
    }

    /**
     * Converte a entidade Solicitacao em DTO de resposta sem nome de responsável.
     */
    public SolicitacaoResponse toResponse(Solicitacao solicitacao) {
        return toResponse(solicitacao, null);
    }

    /**
     * Converte a entidade Solicitacao em DTO de resposta com o nome do responsável.
     */
    public SolicitacaoResponse toResponse(Solicitacao solicitacao, String nomeResponsavel) {
        if (solicitacao == null) {
            return null;
        }
        return new SolicitacaoResponse(
                solicitacao.getId(),
                solicitacao.getNumero(),
                solicitacao.getSolicitanteId(),
                solicitacao.getMaquinaId(),
                solicitacao.getTipo(),
                solicitacao.getDescricao(),
                solicitacao.getPrioridade(),
                solicitacao.getStatus(),
                solicitacao.getCriadoEm(),
                nomeResponsavel
        );
    }
}
