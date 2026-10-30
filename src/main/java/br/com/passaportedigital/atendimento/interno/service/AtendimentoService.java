package br.com.passaportedigital.atendimento.interno.service;

import br.com.passaportedigital.atendimento.interno.entity.Atendimento;
import br.com.passaportedigital.atendimento.interno.mapper.AtendimentoMapper;
import br.com.passaportedigital.atendimento.interno.repository.AtendimentoRepository;
import br.com.passaportedigital.atendimento.publico.AtendimentoContract;
import br.com.passaportedigital.atendimento.publico.dto.request.AtendimentoRequest;
import br.com.passaportedigital.atendimento.publico.dto.response.AtendimentoResponse;
import br.com.passaportedigital.atendimento.publico.dto.response.CategoriaDto;
import br.com.passaportedigital.identidade.publico.IdentityContract;
import br.com.passaportedigital.identidade.publico.Role;
import br.com.passaportedigital.identidade.publico.UserDto;
import br.com.passaportedigital.shared.exception.ForbiddenException;
import br.com.passaportedigital.shared.exception.InvalidDataException;
import br.com.passaportedigital.shared.exception.NotFoundException;
import br.com.passaportedigital.solicitacao.interno.service.SolicitacaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.com.passaportedigital.maquina.interno.Service.MaquinaService;

import java.time.LocalDateTime;
import java.util.List;

/** Contém as regras de negócio e coordena as operações de atendimento. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AtendimentoService implements AtendimentoContract {

    private final AtendimentoRepository atendimentoRepository;
    private final AtendimentoMapper atendimentoMapper;
    private final IdentityContract identityContract;
    private final MaquinaService maquinaService;
    private final SolicitacaoService solicitacaoService;

    @Transactional
    public AtendimentoResponse criar(AtendimentoRequest request, Long professorAutenticadoId){
        validarProfessor(professorAutenticadoId);

        LocalDateTime dataInicio = LocalDateTime.now();
        validarDataFim(request.dataFim(), dataInicio);

        Atendimento atendimento = atendimentoMapper.toEntity(
                request,professorAutenticadoId,dataInicio
        );

        Atendimento atendimentoSalvo = atendimentoRepository.save(atendimento);

        if("Concluído".equalsIgnoreCase(atendimentoSalvo.getStatus().trim())){
            var solicitacao = solicitacaoService.buscarPorId(
                    atendimentoSalvo.getSolicitacaoId()
            );

            maquinaService.atualizarStatus(
                    solicitacao.getMaquina().getId(),
                    atendimentoSalvo.getStatusMaquina()
            );

            solicitacaoService.concluir(
                    atendimentoSalvo.getSolicitacaoId()
            );
        }

        return atendimentoMapper.toResponse(atendimentoSalvo);
    }

    public List<AtendimentoResponse> listarTodos() {
        return atendimentoRepository.findAll(Sort.by(Sort.Direction.DESC, "dataInicio"))
                .stream()
                .map(atendimentoMapper::toResponse)
                .toList();
    }

    public AtendimentoResponse buscarPorId(Long id) {
        return atendimentoMapper.toResponse(buscarEntidadePorId(id));
    }

    @Transactional
    public AtendimentoResponse atualizar(Long id, AtendimentoRequest request){
        Atendimento atendimento = buscarEntidadePorId(id);

        if(!atendimento.getSolicitacaoId().equals(request.solicitacaoId())){
            throw new InvalidDataException(
                    "Não é permitido trocar a solicitação vinculada a um atendimento existente"
            );
        }

        validarDataFim(request.dataFim(), atendimento.getDataInicio());

        atendimentoMapper.updateEntity(request, atendimento);

        Atendimento atendimentoSalvo = atendimentoRepository.save(atendimento);

        if("Concluído".equalsIgnoreCase(atendimentoSalvo.getStatus().trim())){
            var solicitacao = solicitacaoService.buscarPorId(
                    atendimentoSalvo.getSolicitacaoId()
            );

            maquinaService.atualizarStatus(
                    solicitacao.getMaquina().getId(),
                    atendimentoSalvo.getStatusMaquina()
            );

            solicitacaoService.concluir(
                    atendimentoSalvo.getSolicitacaoId()
            );
        }

        return  atendimentoMapper.toResponse(atendimentoSalvo);
    }

    // --- Implementação do AtendimentoContract (Contrato Público para outros módulos) ---

    @Override
    public List<CategoriaDto> contarPorCategoria() {
        return atendimentoRepository.contarPorCategoriaTecnica();
    }

    private Atendimento buscarEntidadePorId(Long id) {
        return atendimentoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Atendimento com ID " + id + " não foi encontrado"));
    }

    private void validarProfessor(Long professorId) {
        UserDto professor = identityContract.findById(professorId)
                .orElseThrow(() -> new NotFoundException("Professor autenticado não foi encontrado"));

        if (professor.role() != Role.PROFESSOR) {
            // Defesa adicional: o Controller também restringe a operação pelo perfil do JWT.
            throw new ForbiddenException("Somente um professor pode registrar um atendimento");
        }
    }

    private void validarDataFim(LocalDateTime dataFim, LocalDateTime dataInicio) {
        if (dataFim != null && dataFim.isBefore(dataInicio)) {
            throw new InvalidDataException("A data de conclusão não pode ser anterior à data de início");
        }
    }
}
