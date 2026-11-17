package br.com.passaportedigital.atendimento.publico.dto.response;

import br.com.passaportedigital.atendimento.publico.STATUS_ATENDIMENTO;
import br.com.passaportedigital.maquina.publico.STATUS_MAQUINA;
import br.com.passaportedigital.solicitacao.publico.CATEGORIA_TECNICA;
import br.com.passaportedigital.solicitacao.publico.PRIORIDADE;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Dados de um atendimento retornados pela API")
public record AtendimentoResponse(
        Long id,
        Long solicitacaoId,
        Long professorId,
        LocalDateTime dataInicio,
        LocalDateTime dataFim,
        String nomeResponsavel,
        PRIORIDADE prioridade,
        CATEGORIA_TECNICA categoriaTecnica,
        STATUS_ATENDIMENTO status,
        String parecerTecnico,
        String acoesPreventivas,
        String acoesCorretivas,
        STATUS_MAQUINA statusMaquina
) {}
