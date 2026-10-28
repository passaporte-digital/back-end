package br.com.passaportedigital.atendimento.interno.mapper;

import br.com.passaportedigital.atendimento.interno.entity.Atendimento;
import br.com.passaportedigital.atendimento.publico.dto.request.AtendimentoRequest;
import br.com.passaportedigital.atendimento.publico.dto.response.AtendimentoResponse;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/** Converte os DTOs públicos para a entidade interna e vice-versa. */
@Component
public class AtendimentoMapper {

    public Atendimento toEntity(AtendimentoRequest request, Long professorId, LocalDateTime dataInicio) {
        return Atendimento.builder()
                .solicitacaoId(request.solicitacaoId())
                .professorId(professorId)
                .dataInicio(dataInicio)
                .dataFim(request.dataFim())
                .nomeResponsavel(request.nomeResponsavel().trim())
                .prioridade(request.prioridade().trim())
                .categoriaTecnica(request.categoriaTecnica().trim())
                .status(request.status().trim())
                .parecerTecnico(request.parecerTecnico().trim())
                .acoesPreventivas(request.acoesPreventivas().trim())
                .acoesCorretivas(request.acoesCorretivas().trim())
                .statusMaquina(request.statusMaquina().trim())
                .build();
    }

    /** Atualiza os campos editáveis sem trocar o professor que abriu o atendimento nem a data de início. */
    public void updateEntity(AtendimentoRequest request, Atendimento atendimento) {
        atendimento.setDataFim(request.dataFim());
        atendimento.setNomeResponsavel(request.nomeResponsavel().trim());
        atendimento.setPrioridade(request.prioridade().trim());
        atendimento.setCategoriaTecnica(request.categoriaTecnica().trim());
        atendimento.setStatus(request.status().trim());
        atendimento.setParecerTecnico(request.parecerTecnico().trim());
        atendimento.setAcoesPreventivas(request.acoesPreventivas().trim());
        atendimento.setAcoesCorretivas(request.acoesCorretivas().trim());
        atendimento.setStatusMaquina(request.statusMaquina().trim());
    }

    public AtendimentoResponse toResponse(Atendimento atendimento) {
        return new AtendimentoResponse(
                atendimento.getId(),
                atendimento.getSolicitacaoId(),
                atendimento.getProfessorId(),
                atendimento.getDataInicio(),
                atendimento.getDataFim(),
                atendimento.getNomeResponsavel(),
                atendimento.getPrioridade(),
                atendimento.getCategoriaTecnica(),
                atendimento.getStatus(),
                atendimento.getParecerTecnico(),
                atendimento.getAcoesPreventivas(),
                atendimento.getAcoesCorretivas(),
                atendimento.getStatusMaquina()
        );
    }
}
