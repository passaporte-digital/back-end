package br.com.passaportedigital.solicitacao.interno.service;

import br.com.passaportedigital.shared.exception.ConflictException;
import br.com.passaportedigital.shared.exception.ForbiddenException;
import br.com.passaportedigital.shared.exception.NotFoundException;
import br.com.passaportedigital.shared.storage.ArmazenamentoImagemService;
import br.com.passaportedigital.shared.storage.ArquivoArmazenado;
import br.com.passaportedigital.solicitacao.interno.entity.AnexoSolicitacao;
import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.interno.repository.AnexoSolicitacaoRepository;
import br.com.passaportedigital.solicitacao.interno.repository.SolicitacaoRepository;
import br.com.passaportedigital.solicitacao.publico.dto.response.AnexoResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Regras dos anexos (fotos) de uma solicitação.
 * Aluno só mexe nas próprias solicitações; professor pode consultar qualquer uma.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnexoSolicitacaoService {

    /** Limite de fotos por solicitação. Ajuste conforme a regra do projeto. */
    private static final int MAX_ANEXOS_POR_SOLICITACAO = 5;

    private final AnexoSolicitacaoRepository anexoRepository;
    private final SolicitacaoRepository solicitacaoRepository;
    private final ArmazenamentoImagemService armazenamento;

    @Transactional
    public AnexoResponse anexar(Long solicitacaoId, Long usuarioId, MultipartFile arquivo) {
        Solicitacao solicitacao = solicitacaoRepository.findByIdForUpdate(solicitacaoId)
                .orElseThrow(() -> new NotFoundException("Solicitação não encontrada"));

        if (!solicitacao.getSolicitanteId().equals(usuarioId)) {
            throw new ForbiddenException("Você só pode anexar arquivos às suas próprias solicitações.");
        }
        if (anexoRepository.countBySolicitacaoId(solicitacaoId) >= MAX_ANEXOS_POR_SOLICITACAO) {
            throw new ConflictException(
                    "Limite de " + MAX_ANEXOS_POR_SOLICITACAO + " anexos por solicitação atingido.");
        }

        ArquivoArmazenado salvo = armazenamento.salvar(arquivo, "solicitacoes");

        AnexoSolicitacao anexo;
        try {
            anexo = anexoRepository.saveAndFlush(AnexoSolicitacao.builder()
                    .solicitacaoId(solicitacaoId)
                    .urlArquivo(salvo.url())
                    .tamanhoBytes(salvo.tamanhoBytes())
                    .build());
        } catch (RuntimeException falhaAoPersistir) {
            removerUploadSemRegistro(solicitacaoId, salvo);
            throw falhaAoPersistir;
        }

        registrarLimpezaSeTransacaoReverter(solicitacaoId, salvo);

        return AnexoResponse.from(anexo);
    }

    @Transactional(readOnly = true)
    public List<AnexoResponse> listar(Long solicitacaoId, Long usuarioId, boolean professor) {
        Solicitacao solicitacao = buscarSolicitacao(solicitacaoId);

        if (!professor && !solicitacao.getSolicitanteId().equals(usuarioId)) {
            throw new ForbiddenException("Você não tem acesso aos anexos desta solicitação.");
        }

        return anexoRepository.findBySolicitacaoId(solicitacaoId).stream()
                .map(AnexoResponse::from)
                .toList();
    }

    private Solicitacao buscarSolicitacao(Long solicitacaoId) {
        return solicitacaoRepository.findById(solicitacaoId)
                .orElseThrow(() -> new NotFoundException("Solicitação não encontrada"));
    }

    private void registrarLimpezaSeTransacaoReverter(Long solicitacaoId, ArquivoArmazenado arquivo) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != TransactionSynchronization.STATUS_COMMITTED) {
                    removerUploadSemRegistro(solicitacaoId, arquivo);
                }
            }
        });
    }

    private void removerUploadSemRegistro(Long solicitacaoId, ArquivoArmazenado arquivo) {
        try {
            armazenamento.remover(arquivo.publicId());
        } catch (RuntimeException falhaAoRemover) {
            log.error("Erro ao remover anexo de imagem órfão no Cloudinary (solicitacaoId={}, publicId={})",
                    solicitacaoId, arquivo.publicId(), falhaAoRemover);
        }
    }
}
