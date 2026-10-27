package br.com.passaportedigital.atendimento.publico.dto.response;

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
        String prioridade,
        String categoriaTecnica,
        String status,
        String parecerTecnico,
        String acoesPreventivas,
        String acoesCorretivas,
        String statusMaquina
) {}
