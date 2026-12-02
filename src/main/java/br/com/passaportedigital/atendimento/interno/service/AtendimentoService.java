package br.com.passaportedigital.atendimento.interno.service;

import br.com.passaportedigital.atendimento.interno.entity.Atendimento;
import br.com.passaportedigital.atendimento.interno.mapper.AtendimentoMapper;
import br.com.passaportedigital.atendimento.interno.repository.AtendimentoRepository;
import br.com.passaportedigital.atendimento.publico.AtendimentoContract;
import br.com.passaportedigital.atendimento.publico.enums.StatusAtendimento;
import br.com.passaportedigital.atendimento.publico.dto.request.AtendimentoRequest;
import br.com.passaportedigital.atendimento.publico.dto.request.EncaminharSolicitacaoRequest;
import br.com.passaportedigital.atendimento.publico.dto.response.AtendimentoResponse;
import br.com.passaportedigital.atendimento.publico.dto.response.CategoriaDto;
import br.com.passaportedigital.identidade.publico.IdentityContract;
import br.com.passaportedigital.identidade.publico.enums.Role;
import br.com.passaportedigital.identidade.publico.dto.response.UserDto;
import br.com.passaportedigital.maquina.publico.MaquinaContract;
import br.com.passaportedigital.maquina.publico.enums.StatusMaquina;
import br.com.passaportedigital.shared.exception.ConflictException;
import br.com.passaportedigital.shared.exception.ForbiddenException;
import br.com.passaportedigital.shared.exception.InvalidDataException;
import br.com.passaportedigital.shared.exception.NotFoundException;
import br.com.passaportedigital.solicitacao.publico.enums.StatusSolicitacao;
import br.com.passaportedigital.solicitacao.publico.SolicitacaoContract;
import br.com.passaportedigital.solicitacao.publico.dto.response.SolicitacaoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

        if (atendimentoRepository.existsBySolicitacaoId(request.solicitacaoId())) {
            throw new ConflictException("Já existe um atendimento para esta solicitação");
        }

        LocalDateTime dataInicio = LocalDateTime.now();
        Atendimento atendimento = atendimentoMapper.toEntity(request, professorAutenticadoId, dataInicio);
        aplicarRegraDeConclusao(atendimento);
        validarConsistenciaConclusao(atendimento);

        SolicitacaoResponse solicitacao = buscarSolicitacao(request.solicitacaoId());
        if (StatusSolicitacao.CANCELADO.equals(solicitacao.status())) {
            throw new ConflictException("Não é possível criar atendimento para uma solicitação cancelada");
        }


        Atendimento salvo;
        try {
            salvo = atendimentoRepository.save(atendimento);
        } catch (DataIntegrityViolationException e) {
            // A pré-checagem (existsBy) pode ser burlada por requisições simultâneas;
            // a constraint de unicidade em solicitacao_id garante a regra de negócio.
            throw new ConflictException("Já existe um atendimento para esta solicitação");
        }
        sincronizarSolicitacaoEMaquina(salvo, solicitacao);


        return atendimentoMapper.toResponse(salvo);
    }

    @Transactional
    public AtendimentoResponse encaminhar(EncaminharSolicitacaoRequest request, Long professorId) {
        validarProfessor(professorId);

        solicitacaoContract.encaminhar(request.solicitacaoId(), request.prioridade());
        SolicitacaoResponse solicitacao = buscarSolicitacao(request.solicitacaoId());

        Atendimento atendimento = atendimentoRepository
                .findFirstBySolicitacaoIdOrderByDataInicioDesc(request.solicitacaoId())
                .map(existente -> {
                    atendimentoMapper.atualizarEncaminhamento(request, existente);
                    return existente;
                })
                .orElseGet(() -> atendimentoMapper.encaminhar(request, professorId, LocalDateTime.now()));


        Atendimento salvo;
        try {
            salvo = atendimentoRepository.save(atendimento);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Já existe um atendimento para esta solicitação");
        }
        maquinaContract.atualizarStatus(solicitacao.maquinaId(), salvo.getStatusMaquina());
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

        StatusAtendimento statusAnterior = atendimento.getStatus();
        atendimentoMapper.updateEntity(request, atendimento);
        aplicarRegraDeConclusao(atendimento);

        if (StatusAtendimento.CONCLUIDO.equals(statusAnterior)
                && StatusAtendimento.EM_ANDAMENTO.equals(atendimento.getStatus())
                && StatusMaquina.OPERANDO.equals(atendimento.getStatusMaquina())) {
            throw new ConflictException("Atendimento concluído só pode ser reaberto se a máquina não estiver operando");
        }

        validarConsistenciaConclusao(atendimento);

        Atendimento atendimentoSalvo = atendimentoRepository.save(atendimento);
        sincronizarSolicitacaoEMaquina(atendimentoSalvo);

        return  atendimentoMapper.toResponse(atendimentoSalvo);
    }

    // --- Implementação do AtendimentoContract (Contrato Público para outros módulos) ---

    @Override
    public List<CategoriaDto> contarPorCategoria() {
        return atendimentoRepository.contarPorCategoriaTecnica();
    }

    @Override
    public Optional<String> findNomeResponsavelMaisRecentePorSolicitacaoId(Long solicitacaoId) {
        return atendimentoRepository
                .findFirstBySolicitacaoIdOrderByDataInicioDesc(solicitacaoId)
                .map(Atendimento::getNomeResponsavel);
    }

    @Override
    public Map<Long, String> findNomesResponsaveisMaisRecentesPorSolicitacaoIds(Collection<Long> solicitacaoIds) {
        if (solicitacaoIds == null || solicitacaoIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, String> responsaveis = new HashMap<>();
        for (Object[] linha : atendimentoRepository.findResponsaveisPorSolicitacaoIds(solicitacaoIds)) {
            Long solicitacaoId = (Long) linha[0];
            String nomeResponsavel = (String) linha[1];
            responsaveis.putIfAbsent(solicitacaoId, nomeResponsavel);
        }
        return responsaveis;
    }

    private Atendimento buscarEntidadePorId(Long id) {
        return atendimentoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Atendimento com ID " + id + " não foi encontrado"));
    }

    private SolicitacaoResponse buscarSolicitacao(Long solicitacaoId) {
        return solicitacaoContract.findById(solicitacaoId)
                .orElseThrow(() -> new NotFoundException("Solicitação não encontrada"));
    }

    private void validarProfessor(Long professorId) {
        UserDto professor = identityContract.findById(professorId)
                .orElseThrow(() -> new NotFoundException("Professor autenticado não foi encontrado"));

        if (professor.role() != Role.PROFESSOR) {
            // Defesa adicional: o Controller também restringe a operação pelo perfil do JWT.
            throw new ForbiddenException("Somente um professor pode registrar um atendimento");
        }
    }

    private void aplicarRegraDeConclusao(Atendimento atendimento) {
        if (!StatusMaquina.OPERANDO.equals(atendimento.getStatusMaquina())) {
            atendimento.setStatus(StatusAtendimento.EM_ANDAMENTO);
            atendimento.setDataFim(null);
        }
    }

    private void sincronizarSolicitacaoEMaquina(Atendimento atendimento) {
        sincronizarSolicitacaoEMaquina(atendimento, buscarSolicitacao(atendimento.getSolicitacaoId()));
    }

    private void sincronizarSolicitacaoEMaquina(Atendimento atendimento, SolicitacaoResponse solicitacao) {
        maquinaContract.atualizarStatus(
                solicitacao.maquinaId(), atendimento.getStatusMaquina());

        if (StatusAtendimento.CONCLUIDO.equals(atendimento.getStatus())) {
            solicitacaoContract.concluir(atendimento.getSolicitacaoId());
        } else if (!StatusMaquina.OPERANDO.equals(atendimento.getStatusMaquina())) {
            solicitacaoContract.reabrirParaManutencao(atendimento.getSolicitacaoId());
        }
    }

    private void validarConsistenciaConclusao(Atendimento atendimento) {
        LocalDateTime dataFim = atendimento.getDataFim();

        if (StatusAtendimento.CONCLUIDO.equals(atendimento.getStatus()) && dataFim == null) {
            throw new InvalidDataException("A data de conclusão é obrigatória para um atendimento concluído");
        }

        if (StatusAtendimento.EM_ANDAMENTO.equals(atendimento.getStatus()) && dataFim != null) {
            throw new InvalidDataException("A data de conclusão deve ficar vazia enquanto o atendimento estiver em andamento");
        }

        if (dataFim != null && dataFim.isBefore(atendimento.getDataInicio())) {
            throw new InvalidDataException("A data de conclusão não pode ser anterior à data de início");
        }

        if (dataFim != null && dataFim.isAfter(LocalDateTime.now())) {
            throw new InvalidDataException("A data de conclusão não pode estar no futuro");
        }
    }
}
