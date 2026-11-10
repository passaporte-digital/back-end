package br.com.passaportedigital.atendimento.interno.service;

import br.com.passaportedigital.atendimento.interno.entity.Atendimento;
import br.com.passaportedigital.atendimento.interno.mapper.AtendimentoMapper;
import br.com.passaportedigital.atendimento.interno.repository.AtendimentoRepository;
import br.com.passaportedigital.atendimento.publico.AtendimentoContract;
import br.com.passaportedigital.atendimento.publico.STATUS_ATENDIMENTO;
import br.com.passaportedigital.atendimento.publico.dto.request.AtendimentoRequest;
import br.com.passaportedigital.atendimento.publico.dto.request.EncaminharSolicitacaoRequest;
import br.com.passaportedigital.atendimento.publico.dto.response.AtendimentoResponse;
import br.com.passaportedigital.atendimento.publico.dto.response.CategoriaDto;
import br.com.passaportedigital.identidade.publico.IdentityContract;
import br.com.passaportedigital.identidade.publico.Role;
import br.com.passaportedigital.identidade.publico.UserDto;
import br.com.passaportedigital.maquina.publico.MaquinaContract;
import br.com.passaportedigital.shared.exception.ForbiddenException;
import br.com.passaportedigital.shared.exception.InvalidDataException;
import br.com.passaportedigital.shared.exception.NotFoundException;
import br.com.passaportedigital.solicitacao.publico.SolicitacaoContract;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final SolicitacaoContract solicitacaoContract;
    private final MaquinaContract maquinaContract;


    @Transactional
    public AtendimentoResponse criar(AtendimentoRequest request, Long professorAutenticadoId) {
        validarProfessor(professorAutenticadoId);

        LocalDateTime dataInicio = LocalDateTime.now();
        validarDataFim(request.dataFim(), dataInicio);

        Atendimento atendimento = atendimentoRepository.save(
                atendimentoMapper.toEntity(request, professorAutenticadoId, dataInicio));

        if (STATUS_ATENDIMENTO.CONCLUIDO.equals(atendimento.getStatus())) {
            var solicitacao = solicitacaoContract.findById(atendimento.getSolicitacaoId())
                    .orElseThrow(() -> new NotFoundException("Solicitação não encontrada"));

            maquinaContract.atualizarStatus(solicitacao.maquinaId(), atendimento.getStatusMaquina());
            solicitacaoContract.concluir(atendimento.getSolicitacaoId());
        }

        return atendimentoMapper.toResponse(atendimento);
    }

    @Transactional
    public AtendimentoResponse encaminhar(EncaminharSolicitacaoRequest request, Long professorId) {
        validarProfessor(professorId);
        solicitacaoContract.findById(request.solicitacaoId())
                .orElseThrow(() -> new NotFoundException("Solicitação não encontrada"));

        Atendimento atendimento = atendimentoRepository
                .findFirstBySolicitacaoIdOrderByDataInicioDesc(request.solicitacaoId())
                .map(existente -> {
                    atendimentoMapper.atualizarEncaminhamento(request, existente);
                    return existente;
                })
                .orElseGet(() -> atendimentoMapper.encaminhar(request, professorId, LocalDateTime.now()));

        Atendimento salvo = atendimentoRepository.save(atendimento);
        solicitacaoContract.encaminhar(request.solicitacaoId(), request.prioridade());
        return atendimentoMapper.toResponse(salvo);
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

        if(STATUS_ATENDIMENTO.CONCLUIDO.equals(atendimentoSalvo.getStatus())){
            var solicitacao = solicitacaoContract.findById(
                    atendimentoSalvo.getSolicitacaoId()
            ).orElseThrow(() -> new NotFoundException("Solicitação não encontrada"));

            maquinaContract.atualizarStatus(
                    solicitacao.maquinaId(),
                    atendimentoSalvo.getStatusMaquina()
            );

            solicitacaoContract.concluir(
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
