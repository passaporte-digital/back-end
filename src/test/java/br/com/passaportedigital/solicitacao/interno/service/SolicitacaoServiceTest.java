package br.com.passaportedigital.solicitacao.interno.service;

import br.com.passaportedigital.identidade.publico.IdentityContract;
import br.com.passaportedigital.identidade.publico.enums.Role;
import br.com.passaportedigital.identidade.publico.dto.response.UserDto;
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
import br.com.passaportedigital.solicitacao.publico.dto.response.SolicitacaoMensalDto;
import br.com.passaportedigital.solicitacao.publico.dto.response.SolicitacaoResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SolicitacaoServiceTest {

    @Mock SolicitacaoRepository solicitacaoRepository;
    @Mock MaquinaContract maquinaContract;
    @Mock IdentityContract identityContract;

    @InjectMocks SolicitacaoService solicitacaoService;

    @Test
    void reabrirParaManutencaoRetomaSolicitacaoConcluida() {
        Solicitacao solicitacao = solicitacao(StatusSolicitacao.CONCLUIDA);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(solicitacao));
        when(solicitacaoRepository.save(solicitacao)).thenReturn(solicitacao);

        solicitacaoService.reabrirParaManutencao(1L);

        assertThat(solicitacao.getStatus()).isEqualTo(StatusSolicitacao.EM_MANUTENCAO);
        verify(solicitacaoRepository).save(solicitacao);
    }

    @Test
    void reabrirParaManutencaoNaoReabreSolicitacaoCancelada() {
        Solicitacao solicitacao = solicitacao(StatusSolicitacao.CANCELADO);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(solicitacao));

        assertThatThrownBy(() -> solicitacaoService.reabrirParaManutencao(1L))
                .isInstanceOf(ConflictException.class);

        assertThat(solicitacao.getStatus()).isEqualTo(StatusSolicitacao.CANCELADO);
        verify(solicitacaoRepository, never()).save(solicitacao);
    }

    @Test
    void toResponsePreencheResponsavelQuandoInformado() {
        Solicitacao solicitacao = solicitacaoCompleta();

        SolicitacaoResponse response = solicitacaoService.toResponse(solicitacao, "Prof. Carlos");

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.numero()).isEqualTo("SOL-2026-0001");
        assertThat(response.nomeResponsavel()).isEqualTo("Prof. Carlos");
    }

    @Test
    void toResponseDeixaResponsavelNuloQuandoNaoInformado() {
        Solicitacao solicitacao = solicitacaoCompleta();

        SolicitacaoResponse response = solicitacaoService.toResponse(solicitacao);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.nomeResponsavel()).isNull();
    }

    @Test
    void registrarRejeitaCategoriaTecnicaNulaComInvalidDataException() {
        assertThatThrownBy(() -> solicitacaoService.registrar(10L, 20L, null, "Falha", Prioridade.MEDIA))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("Categoria técnica é obrigatória");

        verify(solicitacaoRepository, never()).save(any());
    }

    @Test
    void registrarCriaSolicitacaoEmAnaliseEGeraNumeroDefinitivo() {
        when(identityContract.findById(10L)).thenReturn(Optional.of(
                new UserDto(10L, "aluno@ex.com", "Aluno", Role.ALUNO, LocalDate.now(), null)));
        when(maquinaContract.existsById(20L)).thenReturn(true);
        when(solicitacaoRepository.save(any(Solicitacao.class))).thenAnswer(invocation -> {
            Solicitacao s = invocation.getArgument(0);
            if (s.getId() == null) {
                s.setId(7L);
            }
            return s;
        });

        Solicitacao criada = solicitacaoService.registrar(10L, 20L, CategoriaTecnica.MECANICA, "Ruído", Prioridade.ALTA);

        assertThat(criada.getStatus()).isEqualTo(StatusSolicitacao.EM_ANALISE);
        assertThat(criada.getNumero()).isEqualTo(String.format("SOL-%d-0007", Year.now().getValue()));
    }

    @Test
    void registrarRejeitaUsuarioOuMaquinaInexistente() {
        when(identityContract.findById(10L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> solicitacaoService.registrar(10L, 20L, CategoriaTecnica.MECANICA, "Ruído", Prioridade.MEDIA))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Usuário");

        when(identityContract.findById(10L)).thenReturn(Optional.of(
                new UserDto(10L, "aluno@ex.com", "Aluno", Role.ALUNO, LocalDate.now(), null)));
        when(maquinaContract.existsById(20L)).thenReturn(false);
        assertThatThrownBy(() -> solicitacaoService.registrar(10L, 20L, CategoriaTecnica.MECANICA, "Ruído", Prioridade.MEDIA))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Máquina");
    }

    @Test
    void encaminharEConcluirRespeitamTransicoesDeStatus() {
        Solicitacao emAnalise = solicitacao(StatusSolicitacao.EM_ANALISE);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(emAnalise));
        when(solicitacaoRepository.save(any(Solicitacao.class))).thenAnswer(i -> i.getArgument(0));

        Solicitacao encaminhada = solicitacaoService.encaminharSolicitacao(1L, Prioridade.URGENTE);
        assertThat(encaminhada.getStatus()).isEqualTo(StatusSolicitacao.EM_MANUTENCAO);
        assertThat(encaminhada.getPrioridade()).isEqualTo(Prioridade.URGENTE);

        solicitacaoService.concluir(1L);
        assertThat(emAnalise.getStatus()).isEqualTo(StatusSolicitacao.CONCLUIDA);

        solicitacaoService.concluir(1L); // idempotente quando já concluída
        assertThatThrownBy(() -> solicitacaoService.encaminharSolicitacao(1L, Prioridade.BAIXA))
                .isInstanceOf(ConflictException.class);

        Solicitacao cancelada = solicitacao(StatusSolicitacao.CANCELADO);
        when(solicitacaoRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(cancelada));
        assertThatThrownBy(() -> solicitacaoService.concluir(2L))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void consultasEContadoresRetornamDadosDoRepositorio() {
        Solicitacao completa = solicitacaoCompleta();
        when(solicitacaoRepository.findById(1L)).thenReturn(Optional.of(completa));
        when(solicitacaoRepository.findById(99L)).thenReturn(Optional.empty());
        when(solicitacaoRepository.findAll()).thenReturn(List.of(completa));
        when(solicitacaoRepository.findBySolicitanteId(10L)).thenReturn(List.of(completa));
        when(solicitacaoRepository.countByStatusNot(StatusSolicitacao.CANCELADO)).thenReturn(10L);
        when(solicitacaoRepository.countByStatus(StatusSolicitacao.EM_ANALISE)).thenReturn(4L);
        when(solicitacaoRepository.countByStatus(StatusSolicitacao.EM_MANUTENCAO)).thenReturn(3L);
        when(solicitacaoRepository.countByStatus(StatusSolicitacao.CONCLUIDA)).thenReturn(3L);
        when(solicitacaoRepository.contarSolicitacoesPorMes()).thenReturn(List.of(new SolicitacaoMensalDto(2026, 12, 1)));
        when(solicitacaoRepository.existsById(1L)).thenReturn(true);

        assertThat(solicitacaoService.buscarPorId(1L)).isSameAs(completa);
        assertThatThrownBy(() -> solicitacaoService.buscarPorId(99L)).isInstanceOf(NotFoundException.class);
        assertThat(solicitacaoService.listarTodas()).hasSize(1);
        assertThat(solicitacaoService.listarPorSolicitante(10L)).hasSize(1);
        assertThat(solicitacaoService.countTotal()).isEqualTo(10L);
        assertThat(solicitacaoService.countEmAnalise()).isEqualTo(4L);
        assertThat(solicitacaoService.countEmManutencao()).isEqualTo(3L);
        assertThat(solicitacaoService.countConcluidas()).isEqualTo(3L);
        assertThat(solicitacaoService.contarPorMes()).hasSize(1);
        assertThat(solicitacaoService.existsById(1L)).isTrue();
        assertThat(solicitacaoService.findById(1L)).isPresent();
    }

    @Test
    void professorCancelaSolicitacaoEmAnaliseComSucesso() {
        Solicitacao solicitacao = solicitacao(StatusSolicitacao.EM_ANALISE);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(solicitacao));
        when(solicitacaoRepository.save(any(Solicitacao.class))).thenAnswer(i -> i.getArgument(0));

        Solicitacao cancelada = solicitacaoService.cancelarSolicitacao(1L, 99L, true);

        assertThat(cancelada.getStatus()).isEqualTo(StatusSolicitacao.CANCELADO);
        verify(solicitacaoRepository).save(solicitacao);
    }

    @Test
    void professorCancelaSolicitacaoEmManutencaoComSucesso() {
        Solicitacao solicitacao = solicitacao(StatusSolicitacao.EM_MANUTENCAO);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(solicitacao));
        when(solicitacaoRepository.save(any(Solicitacao.class))).thenAnswer(i -> i.getArgument(0));

        Solicitacao cancelada = solicitacaoService.cancelarSolicitacao(1L, 99L, true);

        assertThat(cancelada.getStatus()).isEqualTo(StatusSolicitacao.CANCELADO);
        verify(solicitacaoRepository).save(solicitacao);
    }

    @Test
    void alunoCancelaPropriaSolicitacaoEmAnaliseComSucesso() {
        Solicitacao solicitacao = solicitacaoCompleta();
        solicitacao.setStatus(StatusSolicitacao.EM_ANALISE);
        solicitacao.setSolicitanteId(10L);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(solicitacao));
        when(solicitacaoRepository.save(any(Solicitacao.class))).thenAnswer(i -> i.getArgument(0));

        Solicitacao cancelada = solicitacaoService.cancelarSolicitacao(1L, 10L, false);

        assertThat(cancelada.getStatus()).isEqualTo(StatusSolicitacao.CANCELADO);
        verify(solicitacaoRepository).save(solicitacao);
    }

    @Test
    void cancelarRejeitaSolicitacaoJaConcluida() {
        Solicitacao solicitacao = solicitacao(StatusSolicitacao.CONCLUIDA);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(solicitacao));

        assertThatThrownBy(() -> solicitacaoService.cancelarSolicitacao(1L, 99L, true))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("concluída não pode ser cancelada");

        verify(solicitacaoRepository, never()).save(any());
    }

    @Test
    void cancelarRejeitaSolicitacaoJaCancelada() {
        Solicitacao solicitacao = solicitacao(StatusSolicitacao.CANCELADO);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(solicitacao));

        assertThatThrownBy(() -> solicitacaoService.cancelarSolicitacao(1L, 99L, true))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("já se encontra cancelada");

        verify(solicitacaoRepository, never()).save(any());
    }

    @Test
    void alunoNaoPodeCancelarSolicitacaoDeOutroUsuario() {
        Solicitacao solicitacao = solicitacaoCompleta();
        solicitacao.setSolicitanteId(10L);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(solicitacao));

        assertThatThrownBy(() -> solicitacaoService.cancelarSolicitacao(1L, 99L, false))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("Você só pode cancelar suas próprias solicitações");

        verify(solicitacaoRepository, never()).save(any());
    }

    @Test
    void alunoNaoPodeCancelarSolicitacaoEmManutencao() {
        Solicitacao solicitacao = solicitacaoCompleta();
        solicitacao.setSolicitanteId(10L);
        solicitacao.setStatus(StatusSolicitacao.EM_MANUTENCAO);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(solicitacao));

        assertThatThrownBy(() -> solicitacaoService.cancelarSolicitacao(1L, 10L, false))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Aluno só pode cancelar solicitações com status em análise");

        verify(solicitacaoRepository, never()).save(any());
    }

    private Solicitacao solicitacao(StatusSolicitacao status) {
        return Solicitacao.builder()
                .id(1L)
                .solicitanteId(10L)
                .status(status)
                .build();
    }

    private Solicitacao solicitacaoCompleta() {
        return Solicitacao.builder()
                .id(1L)
                .numero("SOL-2026-0001")
                .solicitanteId(10L)
                .maquinaId(20L)
                .tipo(CategoriaTecnica.MECANICA)
                .descricao("Problema no motor")
                .prioridade(Prioridade.ALTA)
                .status(StatusSolicitacao.EM_ANALISE)
                .criadoEm(LocalDateTime.now())
                .build();
    }
}
