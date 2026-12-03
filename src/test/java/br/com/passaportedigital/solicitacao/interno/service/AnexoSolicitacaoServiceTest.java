package br.com.passaportedigital.solicitacao.interno.service;

import br.com.passaportedigital.shared.storage.ArmazenamentoImagemService;
import br.com.passaportedigital.shared.storage.ArquivoArmazenado;
import br.com.passaportedigital.shared.exception.ConflictException;
import br.com.passaportedigital.solicitacao.interno.entity.AnexoSolicitacao;
import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.interno.repository.AnexoSolicitacaoRepository;
import br.com.passaportedigital.solicitacao.interno.repository.SolicitacaoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnexoSolicitacaoServiceTest {

    private static final Long SOLICITACAO_ID = 10L;
    private static final Long ALUNO_ID = 20L;

    @Mock AnexoSolicitacaoRepository anexoRepository;
    @Mock SolicitacaoRepository solicitacaoRepository;
    @Mock ArmazenamentoImagemService armazenamento;
    @Mock MultipartFile arquivo;

    @InjectMocks AnexoSolicitacaoService anexoService;

    @Test
    void anexarBloqueiaSolicitacaoAntesDeContarEEnviarArquivo() {
        prepararSolicitacao();
        when(anexoRepository.countBySolicitacaoId(SOLICITACAO_ID)).thenReturn(5L);

        assertThatThrownBy(() -> anexoService.anexar(SOLICITACAO_ID, ALUNO_ID, arquivo))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Limite de 5 anexos");

        verify(solicitacaoRepository).findByIdForUpdate(SOLICITACAO_ID);
        verifyNoInteractions(armazenamento);
        verify(anexoRepository, never()).save(any(AnexoSolicitacao.class));
    }

    @Test
    void anexarRemoveUploadSePersistenciaDoAnexoFalhar() {
        prepararSolicitacao();
        when(anexoRepository.countBySolicitacaoId(SOLICITACAO_ID)).thenReturn(0L);
        when(armazenamento.salvar(arquivo, "solicitacoes"))
                .thenReturn(new ArquivoArmazenado("https://cdn.exemplo/anexo.jpg", "passaporte/anexo-1", 1024));
        RuntimeException falhaBanco = new RuntimeException("falha no banco");
        when(anexoRepository.saveAndFlush(any(AnexoSolicitacao.class))).thenThrow(falhaBanco);

        assertThatThrownBy(() -> anexoService.anexar(SOLICITACAO_ID, ALUNO_ID, arquivo))
                .isSameAs(falhaBanco);

        verify(armazenamento).remover("passaporte/anexo-1");
    }

    @Test
    void anexarUsaBloqueioDaSolicitacaoEGravaAnexoDentroDoLimite() {
        prepararSolicitacao();
        when(anexoRepository.countBySolicitacaoId(SOLICITACAO_ID)).thenReturn(4L);
        when(armazenamento.salvar(arquivo, "solicitacoes"))
                .thenReturn(new ArquivoArmazenado("https://cdn.exemplo/anexo.jpg", "passaporte/anexo-2", 2048));
        when(anexoRepository.saveAndFlush(any(AnexoSolicitacao.class))).thenAnswer(invocation -> {
            AnexoSolicitacao anexo = invocation.getArgument(0);
            anexo.setId(31L);
            return anexo;
        });

        var resultado = anexoService.anexar(SOLICITACAO_ID, ALUNO_ID, arquivo);

        assertThat(resultado.id()).isEqualTo(31L);
        assertThat(resultado.url()).isEqualTo("https://cdn.exemplo/anexo.jpg");
        assertThat(resultado.tamanhoBytes()).isEqualTo(2048L);
        verify(solicitacaoRepository).findByIdForUpdate(SOLICITACAO_ID);
        verify(armazenamento, never()).remover(any());
    }

    private void prepararSolicitacao() {
        when(solicitacaoRepository.findByIdForUpdate(SOLICITACAO_ID)).thenReturn(Optional.of(
                Solicitacao.builder()
                        .id(SOLICITACAO_ID)
                        .solicitanteId(ALUNO_ID)
                        .build()));
    }
}
