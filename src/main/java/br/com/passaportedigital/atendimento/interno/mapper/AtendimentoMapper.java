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
                .prioridade(request.prioridade())
                .categoriaTecnica(request.categoriaTecnica())
                .status(request.status())
                .parecerTecnico(request.parecerTecnico().trim())
                .acoesPreventivas(request.acoesPreventivas().trim())
                .acoesCorretivas(request.acoesCorretivas().trim())
                .statusMaquina(request.statusMaquina().name())
                .build();
    }

    /** Atualiza os campos editáveis sem trocar o professor que abriu o atendimento nem a data de início. */
    public void updateEntity(AtendimentoRequest request, Atendimento atendimento) {
        atendimento.setDataFim(request.dataFim());
        atendimento.setNomeResponsavel(request.nomeResponsavel().trim());
        atendimento.setPrioridade(request.prioridade());
        atendimento.setCategoriaTecnica(request.categoriaTecnica());
        atendimento.setStatus(request.status());
        atendimento.setParecerTecnico(request.parecerTecnico().trim());
        atendimento.setAcoesPreventivas(request.acoesPreventivas().trim());
        atendimento.setAcoesCorretivas(request.acoesCorretivas().trim());
        atendimento.setStatusMaquina(request.statusMaquina().name());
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
