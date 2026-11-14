package br.com.passaportedigital.maquina.interno.Service;

import br.com.passaportedigital.maquina.interno.Mapper.MaquinaMapper;
import br.com.passaportedigital.maquina.interno.entity.Maquina;
import br.com.passaportedigital.maquina.interno.repository.MaquinaRepository;
import br.com.passaportedigital.maquina.publico.STATUS_MAQUINA;
import br.com.passaportedigital.maquina.publico.dto.request.MaquinaRequest;
import br.com.passaportedigital.shared.exception.InvalidDataException;
import br.com.passaportedigital.shared.storage.ArmazenamentoImagemService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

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
        assertThat(resultado.status()).isEqualTo(STATUS_MAQUINA.OPERANDO);
    }

    @Test
    void atualizarStatusPermiteMaquinaParada() {
        Maquina maquina = Maquina.builder()
                .id(1L)
                .codigo("MAQ-001")
                .nome("Torno CNC")
                .status(STATUS_MAQUINA.OPERANDO)
                .build();
        when(maquinaRepository.findById(1L)).thenReturn(Optional.of(maquina));
        when(maquinaRepository.save(maquina)).thenReturn(maquina);

        maquinaService.atualizarStatus(1L, STATUS_MAQUINA.PARADA);

        assertThat(maquina.getStatus()).isEqualTo(STATUS_MAQUINA.PARADA);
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
        when(maquinaRepository.countByStatus(STATUS_MAQUINA.PARADA)).thenReturn(2L);

        assertThat(maquinaService.countParadas()).isEqualTo(2L);
        verify(maquinaRepository).countByStatus(STATUS_MAQUINA.PARADA);
    }
}
