package br.com.passaportedigital.solicitacao.interno.service;

import br.com.passaportedigital.identidade.publico.IdentityContract;
import br.com.passaportedigital.maquina.publico.MaquinaContract;
import br.com.passaportedigital.shared.exception.ConflictException;
import br.com.passaportedigital.shared.exception.ForbiddenException;
import br.com.passaportedigital.shared.exception.InvalidDataException;
import br.com.passaportedigital.shared.exception.NotFoundException;
import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.interno.repository.SolicitacaoRepository;
import br.com.passaportedigital.solicitacao.publico.enums.CategoriaTecnica;
import br.com.passaportedigital.solicitacao.publico.enums.Prioridade;
import br.com.passaportedigital.solicitacao.publico.enums.StatusSolicitacao;
import br.com.passaportedigital.solicitacao.publico.SolicitacaoContract;
import br.com.passaportedigital.solicitacao.publico.dto.response.SolicitacaoMensalDto;
import br.com.passaportedigital.solicitacao.publico.dto.response.SolicitacaoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SolicitacaoService implements SolicitacaoContract {

    private final SolicitacaoRepository solicitacaoRepository;
    private final MaquinaContract maquinaContract;
    private final IdentityContract identityContract;

    @Transactional
    public Solicitacao registrar(
            Long solicitanteId,
            Long maquinaId,
            CategoriaTecnica tipo,
            String descricao,
            Prioridade prioridade) {

        if (tipo == null) {
            throw new InvalidDataException("Categoria técnica é obrigatória.");
        }

        identityContract.findById(solicitanteId)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado."));

        if (!maquinaContract.existsById(maquinaId)) {
            throw new NotFoundException("Máquina não encontrada.");
        }

        Solicitacao solicitacao = Solicitacao.builder()
                .solicitanteId(solicitanteId)
                .maquinaId(maquinaId)
                .tipo(tipo) // agora vem do usuário
                .descricao(descricao)
                .prioridade(prioridade)
                .status(StatusSolicitacao.EM_ANALISE)
                .criadoEm(LocalDateTime.now())
                .numero("TEMP-" + UUID.randomUUID().toString().replace("-", "").substring(0, 25))
                .build();

        Solicitacao salva = solicitacaoRepository.save(solicitacao);

        salva.setNumero(
                String.format("SOL-%d-%04d", Year.now().getValue(), salva.getId())
        );

        return solicitacaoRepository.save(salva);
    }

    @Transactional
    public Solicitacao encaminharSolicitacao(
            Long solicitacaoId,
            Prioridade prioridade) {
        Solicitacao solicitacao = buscarPorIdParaAtualizacao(solicitacaoId);

        if (solicitacao.getStatus() == StatusSolicitacao.CONCLUIDA
                || solicitacao.getStatus() == StatusSolicitacao.CANCELADO) {
            throw new ConflictException("Solicitação concluída ou cancelada não pode ser encaminhada");
        }

        solicitacao.setPrioridade(prioridade);
        solicitacao.setStatus(StatusSolicitacao.EM_MANUTENCAO);

        return solicitacaoRepository.save(solicitacao);
    }

    @Transactional
    @Override
    public void encaminhar(Long solicitacaoId, Prioridade prioridade) {
        encaminharSolicitacao(solicitacaoId, prioridade);
    }

    @Transactional
    @Override
    public void concluir(Long solicitacaoId) {
        Solicitacao solicitacao = buscarPorIdParaAtualizacao(solicitacaoId);

        if (solicitacao.getStatus() == StatusSolicitacao.CONCLUIDA) {
            return;
        }
        if (solicitacao.getStatus() == StatusSolicitacao.CANCELADO) {
            throw new ConflictException("Solicitação cancelada não pode ser concluída");
        }

        solicitacao.setStatus(StatusSolicitacao.CONCLUIDA);
        solicitacaoRepository.save(solicitacao);
    }

    @Transactional
    @Override
    public void reabrirParaManutencao(Long solicitacaoId) {
        Solicitacao solicitacao = buscarPorIdParaAtualizacao(solicitacaoId);

        if (solicitacao.getStatus() == StatusSolicitacao.CANCELADO) {
            throw new ConflictException("Solicitação cancelada não pode ser reaberta");
        }

        if (solicitacao.getStatus() != StatusSolicitacao.EM_MANUTENCAO) {
            solicitacao.setStatus(StatusSolicitacao.EM_MANUTENCAO);
            solicitacaoRepository.save(solicitacao);
        }
    }

    @Transactional
    public Solicitacao cancelarSolicitacao(Long solicitacaoId, Long usuarioId, boolean isProfessor) {
        Solicitacao solicitacao = buscarPorIdParaAtualizacao(solicitacaoId);

        if (solicitacao.getStatus() == StatusSolicitacao.CONCLUIDA) {
            throw new ConflictException("Solicitação concluída não pode ser cancelada");
        }

        if (solicitacao.getStatus() == StatusSolicitacao.CANCELADO) {
            throw new ConflictException("Solicitação já se encontra cancelada");
        }

        if (!isProfessor) {
            if (!solicitacao.getSolicitanteId().equals(usuarioId)) {
                throw new ForbiddenException("Você só pode cancelar suas próprias solicitações");
            }
            if (solicitacao.getStatus() != StatusSolicitacao.EM_ANALISE) {
                throw new ConflictException("Aluno só pode cancelar solicitações com status em análise");
            }
        }

        solicitacao.setStatus(StatusSolicitacao.CANCELADO);
        return solicitacaoRepository.save(solicitacao);
    }

    @Transactional
    @Override
    public void cancelar(Long solicitacaoId, Long usuarioId, boolean isProfessor) {
        cancelarSolicitacao(solicitacaoId, usuarioId, isProfessor);
    }

    public Solicitacao buscarPorId(Long solicitacaoId) {
        return solicitacaoRepository.findById(solicitacaoId)
                .orElseThrow(() -> new NotFoundException("Solicitação não encontrada"));
    }

    private Solicitacao buscarPorIdParaAtualizacao(Long solicitacaoId) {
        return solicitacaoRepository.findByIdForUpdate(solicitacaoId)
                .orElseThrow(() -> new NotFoundException("Solicitação não encontrada"));
    }

    public List<Solicitacao> listarTodas() {
        return solicitacaoRepository.findAll();
    }

    public List<Solicitacao> listarPorSolicitante(Long solicitanteId) {
        return solicitacaoRepository.findBySolicitanteId(solicitanteId);
    }

    /**
     * Converte uma solicitação para o DTO com o responsável do atendimento
     * mais recente já resolvido pelo chamador.
     */
    public SolicitacaoResponse toResponse(Solicitacao solicitacao, String nomeResponsavel) {
        return SolicitacaoResponse.from(solicitacao, nomeResponsavel);
    }

    public SolicitacaoResponse toResponse(Solicitacao solicitacao) {
        return toResponse(solicitacao, null);
    }

    // --- Implementação do SolicitacaoContract (Contrato Público para outros módulos) ---

    @Override
    public long countTotal() {
        return solicitacaoRepository.countByStatusNot(StatusSolicitacao.CANCELADO);
    }

    @Override
    public long countEmAnalise() {
        return solicitacaoRepository.countByStatus(StatusSolicitacao.EM_ANALISE);
    }

    @Override
    public long countEmManutencao() {
        return solicitacaoRepository.countByStatus(StatusSolicitacao.EM_MANUTENCAO);
    }

    @Override
    public long countConcluidas() {
        return solicitacaoRepository.countByStatus(StatusSolicitacao.CONCLUIDA);
    }

    @Override
    public List<SolicitacaoMensalDto> contarPorMes() {
        return solicitacaoRepository.contarSolicitacoesPorMes();
    }

    @Override
    public boolean existsById(Long id) {
        return solicitacaoRepository.existsById(id);
    }

    @Override
    public Optional<SolicitacaoResponse> findById(Long id) {
        return solicitacaoRepository.findById(id).map(s -> toResponse(s, null));
    }
}
