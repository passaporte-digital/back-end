package br.com.passaportedigital.maquina.interno.service;

import br.com.passaportedigital.maquina.interno.mapper.MaquinaMapper;
import br.com.passaportedigital.maquina.interno.entity.Maquina;
import br.com.passaportedigital.maquina.interno.exception.IdentificadorDuplicadoException;
import br.com.passaportedigital.maquina.interno.repository.MaquinaRepository;
import br.com.passaportedigital.maquina.publico.enums.StatusMaquina;
import br.com.passaportedigital.maquina.publico.dto.request.MaquinaRequest;
import br.com.passaportedigital.shared.exception.InvalidDataException;
import br.com.passaportedigital.shared.exception.NotFoundException;
import br.com.passaportedigital.shared.storage.ArmazenamentoImagemService;
import br.com.passaportedigital.shared.storage.ArquivoArmazenado;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MaquinaServiceTest {

    @Mock MaquinaRepository maquinaRepository;
    @Spy MaquinaMapper maquinaMapper = new MaquinaMapper();
    @Mock ArmazenamentoImagemService armazenamentoImagem;

    @InjectMocks MaquinaService maquinaService;

    @Test
    void cadastroIniciaMaquinaComoOperando() {
        when(maquinaRepository.gerarProximoCodigo()).thenReturn(1L);
        when(maquinaRepository.existsByCodigo("MAQ-001")).thenReturn(false);
        when(maquinaRepository.save(any(Maquina.class))).thenAnswer(invocation -> {
            Maquina maquina = invocation.getArgument(0);
            maquina.setId(1L);
            return maquina;
        });

        var resultado = maquinaService.save(new MaquinaRequest("Torno CNC", "", null));

        assertThat(resultado.codigo()).isEqualTo("MAQ-001");
        assertThat(resultado.status()).isEqualTo(StatusMaquina.OPERANDO);
        assertThat(resultado.ultimaManutencaoEm()).isNull();
    }

    @Test
    void cadastroRejeitaCodigoDuplicadoAntesDeSalvar() {
        when(maquinaRepository.gerarProximoCodigo()).thenReturn(1L);
        when(maquinaRepository.existsByCodigo("MAQ-001")).thenReturn(true);

        assertThatThrownBy(() -> maquinaService.save(new MaquinaRequest("Torno CNC", null, null)))
                .isInstanceOf(IdentificadorDuplicadoException.class)
                .hasMessageContaining("MAQ-001");

        verify(maquinaRepository, never()).save(any(Maquina.class));
    }

    @Test
    void atualizacaoAlteraDadosSemSobrescreverStatusAtual() {
        Maquina maquina = Maquina.builder()
                .id(1L)
                .codigo("MAQ-001")
                .nome("Nome antigo")
                .descricao("Descrição antiga")
                .status(StatusMaquina.EM_MANUTENCAO)
                .urlFoto("https://example.test/antiga.jpg")
                .build();
        when(maquinaRepository.findById(1L)).thenReturn(Optional.of(maquina));
        when(maquinaRepository.save(maquina)).thenReturn(maquina);

        var resultado = maquinaService.update(
                new MaquinaRequest("Torno CNC", "Descrição nova", "https://example.test/nova.jpg"),
                1L);

        assertThat(resultado.nome()).isEqualTo("Torno CNC");
        assertThat(resultado.descricao()).isEqualTo("Descrição nova");
        assertThat(resultado.urlFoto()).isEqualTo("https://example.test/nova.jpg");
        assertThat(resultado.status()).isEqualTo(StatusMaquina.EM_MANUTENCAO);
    }

    @Test
    void atualizacaoDeMaquinaInexistenteRetornaNotFound() {
        when(maquinaRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> maquinaService.update(new MaquinaRequest("Torno CNC", null, null), 999L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Máquina não encontrada");

        verify(maquinaRepository, never()).save(any(Maquina.class));
    }

    @Test
    void atualizarStatusRegistraDataEHoraAoEntrarEmManutencao() {
        Maquina maquina = Maquina.builder()
                .id(1L)
                .codigo("MAQ-001")
                .nome("Torno CNC")
                .status(StatusMaquina.OPERANDO)
                .build();
        when(maquinaRepository.findById(1L)).thenReturn(Optional.of(maquina));
        when(maquinaRepository.save(maquina)).thenReturn(maquina);

        LocalDateTime antesDaMudanca = LocalDateTime.now();
        maquinaService.atualizarStatus(1L, StatusMaquina.EM_MANUTENCAO);
        LocalDateTime depoisDaMudanca = LocalDateTime.now();

        assertThat(maquina.getStatus()).isEqualTo(StatusMaquina.EM_MANUTENCAO);
        assertThat(maquina.getUltimaManutencaoEm())
                .isNotNull()
                .isBetween(antesDaMudanca, depoisDaMudanca);
        verify(maquinaRepository).save(maquina);
    }

    @Test
    void atualizarStatusNaoRenovaDataEnquantoContinuaEmManutencao() {
        LocalDateTime ultimaManutencao = LocalDateTime.of(2026, 11, 20, 10, 30);
        Maquina maquina = Maquina.builder()
                .id(1L)
                .codigo("MAQ-001")
                .nome("Torno CNC")
                .status(StatusMaquina.EM_MANUTENCAO)
                .ultimaManutencaoEm(ultimaManutencao)
                .build();
        when(maquinaRepository.findById(1L)).thenReturn(Optional.of(maquina));
        when(maquinaRepository.save(maquina)).thenReturn(maquina);

        maquinaService.atualizarStatus(1L, StatusMaquina.EM_MANUTENCAO);

        assertThat(maquina.getUltimaManutencaoEm()).isEqualTo(ultimaManutencao);
        verify(maquinaRepository).save(maquina);
    }

    @Test
    void atualizarStatusPreservaDataDaManutencaoAoSairDela() {
        LocalDateTime ultimaManutencao = LocalDateTime.of(2026, 11, 20, 10, 30);
        Maquina maquina = Maquina.builder()
                .id(1L)
                .codigo("MAQ-001")
                .nome("Torno CNC")
                .status(StatusMaquina.EM_MANUTENCAO)
                .ultimaManutencaoEm(ultimaManutencao)
                .build();
        when(maquinaRepository.findById(1L)).thenReturn(Optional.of(maquina));
        when(maquinaRepository.save(maquina)).thenReturn(maquina);

        maquinaService.atualizarStatus(1L, StatusMaquina.OPERANDO);

        assertThat(maquina.getStatus()).isEqualTo(StatusMaquina.OPERANDO);
        assertThat(maquina.getUltimaManutencaoEm()).isEqualTo(ultimaManutencao);
        verify(maquinaRepository).save(maquina);
    }

    @Test
    void atualizarStatusPermiteMaquinaParada() {
        Maquina maquina = Maquina.builder()
                .id(1L)
                .codigo("MAQ-001")
                .nome("Torno CNC")
                .status(StatusMaquina.OPERANDO)
                .build();
        when(maquinaRepository.findById(1L)).thenReturn(Optional.of(maquina));
        when(maquinaRepository.save(maquina)).thenReturn(maquina);

        maquinaService.atualizarStatus(1L, StatusMaquina.PARADA);

        assertThat(maquina.getStatus()).isEqualTo(StatusMaquina.PARADA);
        verify(maquinaRepository).save(maquina);
    }

    @Test
    void atualizarStatusRejeitaValorNuloAntesDeConsultarBanco() {
        assertThatThrownBy(() -> maquinaService.atualizarStatus(1L, null))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("Status da máquina é obrigatório");

        verify(maquinaRepository, never()).findById(any());
    }

    @Test
    void countParadasConsultaOStatusParada() {
        when(maquinaRepository.countByStatus(StatusMaquina.PARADA)).thenReturn(2L);

        assertThat(maquinaService.countParadas()).isEqualTo(2L);
        verify(maquinaRepository).countByStatus(StatusMaquina.PARADA);
    }

    @Test
    void consultasEContadoresRetornamDadosMapeados() {
        Maquina maquina = Maquina.builder()
                .id(1L)
                .codigo("MAQ-001")
                .nome("Torno CNC")
                .status(StatusMaquina.OPERANDO)
                .build();
        when(maquinaRepository.findAll()).thenReturn(List.of(maquina));
        when(maquinaRepository.findById(1L)).thenReturn(Optional.of(maquina));
        when(maquinaRepository.existsById(1L)).thenReturn(true);
        when(maquinaRepository.countByStatus(StatusMaquina.EM_MANUTENCAO)).thenReturn(3L);
        when(maquinaRepository.countByStatus(StatusMaquina.OPERANDO)).thenReturn(7L);

        assertThat(maquinaService.findAll()).hasSize(1);
        assertThat(maquinaService.findById(1L).codigo()).isEqualTo("MAQ-001");
        assertThat(maquinaService.findPublicById(1L)).isPresent();
        assertThat(maquinaService.existsById(1L)).isTrue();
        assertThat(maquinaService.countEmManutencao()).isEqualTo(3L);
        assertThat(maquinaService.countOperando()).isEqualTo(7L);
    }

    @Test
    void findByIdInexistenteLancaNotFound() {
        when(maquinaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> maquinaService.findById(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void uploadImagemDelegaParaArmazenamentoNaPastaMaquinas() {
        MockMultipartFile arquivo = new MockMultipartFile("arquivo", "foto.jpg", "image/jpeg", new byte[]{1, 2, 3});
        when(armazenamentoImagem.salvar(arquivo, "maquinas"))
                .thenReturn(new ArquivoArmazenado("https://cdn.exemplo/maq.jpg", "passaporte/maq", 3));

        String url = maquinaService.uploadImagem(arquivo);

        assertThat(url).isEqualTo("https://cdn.exemplo/maq.jpg");
    }
}
