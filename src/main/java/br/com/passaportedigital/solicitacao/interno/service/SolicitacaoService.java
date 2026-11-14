package br.com.passaportedigital.solicitacao.interno.service;

import br.com.passaportedigital.identidade.publico.IdentityContract;
import br.com.passaportedigital.atendimento.interno.repository.AtendimentoRepository;
import br.com.passaportedigital.maquina.publico.MaquinaContract;
import br.com.passaportedigital.shared.exception.ConflictException;
import br.com.passaportedigital.shared.exception.NotFoundException;
import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.interno.repository.SolicitacaoRepository;
import br.com.passaportedigital.solicitacao.publico.CATEGORIA_TECNICA;
import br.com.passaportedigital.solicitacao.publico.PRIORIDADE;
import br.com.passaportedigital.solicitacao.publico.STATUS_SOLICITACAO;
import br.com.passaportedigital.solicitacao.publico.SolicitacaoContract;
import br.com.passaportedigital.solicitacao.publico.response.SolicitacaoMensalDto;
import br.com.passaportedigital.solicitacao.publico.response.SolicitacaoResponse;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SolicitacaoService implements SolicitacaoContract {

    private final SolicitacaoRepository solicitacaoRepository;
    private final MaquinaContract maquinaContract;
    private final IdentityContract identityContract;
    private final AtendimentoRepository atendimentoRepository;

    @Transactional
    public Solicitacao registrar(
            Long solicitanteId,
            Long maquinaId,
            CATEGORIA_TECNICA tipo,
            String descricao,
            PRIORIDADE prioridade) {

        if (tipo == null) {
            throw new IllegalArgumentException("Categoria técnica é obrigatória.");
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
                .status(STATUS_SOLICITACAO.EM_ANALISE)
                .criadoEm(LocalDateTime.now())
                .numero("TEMP-" + System.nanoTime())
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
            PRIORIDADE prioridade) {
        Solicitacao solicitacao = solicitacaoRepository.findById(solicitacaoId)
                .orElseThrow(() -> new NotFoundException("Solicitação não encontrada"));

        if (solicitacao.getStatus() == STATUS_SOLICITACAO.CONCLUIDA
                || solicitacao.getStatus() == STATUS_SOLICITACAO.CANCELADO) {
            throw new ConflictException("Solicitação concluída ou cancelada não pode ser encaminhada");
        }

        solicitacao.setPrioridade(prioridade);
        solicitacao.setStatus(STATUS_SOLICITACAO.EM_MANUTENCAO);

        return solicitacaoRepository.save(solicitacao);
    }

    @Override
    public void encaminhar(Long solicitacaoId, PRIORIDADE prioridade) {
        encaminharSolicitacao(solicitacaoId, prioridade);
    }


    @Transactional
    @Override
    public void concluir(Long solicitacaoId) {
        Solicitacao solicitacao = buscarPorId(solicitacaoId);

        if (solicitacao.getStatus() == STATUS_SOLICITACAO.CONCLUIDA) {
            return;
        }
        if (solicitacao.getStatus() == STATUS_SOLICITACAO.CANCELADO) {
            throw new ConflictException("Solicitação cancelada não pode ser concluída");
        }

        solicitacao.setStatus(STATUS_SOLICITACAO.CONCLUIDA);
        solicitacaoRepository.save(solicitacao);
    }

    @Transactional
    @Override
    public void reabrirParaManutencao(Long solicitacaoId) {
        Solicitacao solicitacao = buscarPorId(solicitacaoId);

        if (solicitacao.getStatus() == STATUS_SOLICITACAO.CANCELADO) {
            throw new ConflictException("Solicitação cancelada não pode ser reaberta");
        }

        if (solicitacao.getStatus() != STATUS_SOLICITACAO.EM_MANUTENCAO) {
            solicitacao.setStatus(STATUS_SOLICITACAO.EM_MANUTENCAO);
            solicitacaoRepository.save(solicitacao);
        }
    }

    public Solicitacao buscarPorId(Long solicitacaoId) {
        return solicitacaoRepository.findById(solicitacaoId)
                .orElseThrow(() -> new NotFoundException("Solicitação não encontrada"));
    }

    public List<Solicitacao> listarTodas() {
        return solicitacaoRepository.findAll();
    }

    public List<Solicitacao> listarPorSolicitante(Long solicitanteId) {
        return solicitacaoRepository.findBySolicitanteId(solicitanteId);
    }

    /**
     * Converte uma solicitação para o DTO e inclui o responsável do atendimento
     * mais recente vinculado a ela, quando existir.
     */
    public SolicitacaoResponse toResponse(Solicitacao solicitacao) {
        String nomeResponsavel = atendimentoRepository
                .findFirstBySolicitacaoIdOrderByDataInicioDesc(solicitacao.getId())
                .map(atendimento -> atendimento.getNomeResponsavel())
                .orElse(null);

        return SolicitacaoResponse.from(solicitacao, nomeResponsavel);
    }

    // --- Implementação do SolicitacaoContract (Contrato Público para outros módulos) ---

    @Override
    public long countTotal() {
        return solicitacaoRepository.count();
    }

    @Override
    public long countEmAnalise() {
        return solicitacaoRepository.countByStatus(STATUS_SOLICITACAO.EM_ANALISE);
    }

    @Override
    public long countEmManutencao() {
        return solicitacaoRepository.countByStatus(STATUS_SOLICITACAO.EM_MANUTENCAO);
    }

    @Override
    public long countConcluidas() {
        return solicitacaoRepository.countByStatus(STATUS_SOLICITACAO.CONCLUIDA);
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
        return solicitacaoRepository.findById(id).map(this::toResponse);
    }
}
