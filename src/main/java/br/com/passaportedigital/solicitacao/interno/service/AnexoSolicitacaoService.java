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
import br.com.passaportedigital.solicitacao.publico.response.AnexoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Regras dos anexos (fotos) de uma solicitação.
 * Aluno só mexe nas próprias solicitações; professor pode consultar qualquer uma.
 */
@Service
@RequiredArgsConstructor
public class AnexoSolicitacaoService {

    /** Limite de fotos por solicitação. Ajuste conforme a regra do projeto. */
    private static final int MAX_ANEXOS_POR_SOLICITACAO = 5;

    private final AnexoSolicitacaoRepository anexoRepository;
    private final SolicitacaoRepository solicitacaoRepository;
    private final ArmazenamentoImagemService armazenamento;

    public AnexoResponse anexar(Long solicitacaoId, Long usuarioId, MultipartFile arquivo) {
        Solicitacao solicitacao = buscarSolicitacao(solicitacaoId);

        if (!solicitacao.getSolicitanteId().equals(usuarioId)) {
            throw new ForbiddenException("Você só pode anexar arquivos às suas próprias solicitações.");
        }
        if (anexoRepository.countBySolicitacaoId(solicitacaoId) >= MAX_ANEXOS_POR_SOLICITACAO) {
            throw new ConflictException(
                    "Limite de " + MAX_ANEXOS_POR_SOLICITACAO + " anexos por solicitação atingido.");
        }

        ArquivoArmazenado salvo = armazenamento.salvar(arquivo, "solicitacoes");

        AnexoSolicitacao anexo = anexoRepository.save(AnexoSolicitacao.builder()
                .solicitacaoId(solicitacaoId)
                .urlArquivo(salvo.url())
                .tamanhoBytes(salvo.tamanhoBytes())
                .build());

        return AnexoResponse.from(anexo);
    }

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
}
