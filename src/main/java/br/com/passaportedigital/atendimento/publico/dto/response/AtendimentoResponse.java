package br.com.passaportedigital.atendimento.publico.dto.response;

import br.com.passaportedigital.atendimento.publico.enums.StatusAtendimento;
import br.com.passaportedigital.maquina.publico.enums.StatusMaquina;
import br.com.passaportedigital.solicitacao.publico.enums.CategoriaTecnica;
import br.com.passaportedigital.solicitacao.publico.enums.Prioridade;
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
        Prioridade prioridade,
        CategoriaTecnica categoriaTecnica,
        StatusAtendimento status,
        String parecerTecnico,
        String acoesPreventivas,
        String acoesCorretivas,
        StatusMaquina statusMaquina
) {}
