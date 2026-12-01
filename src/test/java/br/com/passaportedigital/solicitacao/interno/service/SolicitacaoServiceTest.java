package br.com.passaportedigital.solicitacao.interno.service;

import br.com.passaportedigital.identidade.publico.IdentityContract;
import br.com.passaportedigital.identidade.publico.Role;
import br.com.passaportedigital.identidade.publico.UserDto;
import br.com.passaportedigital.maquina.publico.MaquinaContract;
import br.com.passaportedigital.shared.exception.ConflictException;
import br.com.passaportedigital.shared.exception.ForbiddenException;
import br.com.passaportedigital.shared.exception.InvalidDataException;
import br.com.passaportedigital.shared.exception.NotFoundException;
import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.interno.repository.SolicitacaoRepository;
import br.com.passaportedigital.solicitacao.publico.CATEGORIA_TECNICA;
import br.com.passaportedigital.solicitacao.publico.PRIORIDADE;
import br.com.passaportedigital.solicitacao.publico.STATUS_SOLICITACAO;
import br.com.passaportedigital.solicitacao.publico.response.SolicitacaoMensalDto;
import br.com.passaportedigital.solicitacao.publico.response.SolicitacaoResponse;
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
        Solicitacao solicitacao = solicitacao(STATUS_SOLICITACAO.CONCLUIDA);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(solicitacao));
        when(solicitacaoRepository.save(solicitacao)).thenReturn(solicitacao);

        solicitacaoService.reabrirParaManutencao(1L);

        assertThat(solicitacao.getStatus()).isEqualTo(STATUS_SOLICITACAO.EM_MANUTENCAO);
        verify(solicitacaoRepository).save(solicitacao);
    }

    @Test
    void reabrirParaManutencaoNaoReabreSolicitacaoCancelada() {
        Solicitacao solicitacao = solicitacao(STATUS_SOLICITACAO.CANCELADO);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(solicitacao));

        assertThatThrownBy(() -> solicitacaoService.reabrirParaManutencao(1L))
                .isInstanceOf(ConflictException.class);

        assertThat(solicitacao.getStatus()).isEqualTo(STATUS_SOLICITACAO.CANCELADO);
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
        assertThatThrownBy(() -> solicitacaoService.registrar(10L, 20L, null, "Falha", PRIORIDADE.MEDIA))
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

        Solicitacao criada = solicitacaoService.registrar(10L, 20L, CATEGORIA_TECNICA.MECANICA, "Ruído", PRIORIDADE.ALTA);

        assertThat(criada.getStatus()).isEqualTo(STATUS_SOLICITACAO.EM_ANALISE);
        assertThat(criada.getNumero()).isEqualTo(String.format("SOL-%d-0007", Year.now().getValue()));
    }

    @Test
    void registrarRejeitaUsuarioOuMaquinaInexistente() {
        when(identityContract.findById(10L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> solicitacaoService.registrar(10L, 20L, CATEGORIA_TECNICA.MECANICA, "Ruído", PRIORIDADE.MEDIA))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Usuário");

        when(identityContract.findById(10L)).thenReturn(Optional.of(
                new UserDto(10L, "aluno@ex.com", "Aluno", Role.ALUNO, LocalDate.now(), null)));
        when(maquinaContract.existsById(20L)).thenReturn(false);
        assertThatThrownBy(() -> solicitacaoService.registrar(10L, 20L, CATEGORIA_TECNICA.MECANICA, "Ruído", PRIORIDADE.MEDIA))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Máquina");
    }

    @Test
    void encaminharEConcluirRespeitamTransicoesDeStatus() {
        Solicitacao emAnalise = solicitacao(STATUS_SOLICITACAO.EM_ANALISE);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(emAnalise));
        when(solicitacaoRepository.save(any(Solicitacao.class))).thenAnswer(i -> i.getArgument(0));

        Solicitacao encaminhada = solicitacaoService.encaminharSolicitacao(1L, PRIORIDADE.URGENTE);
        assertThat(encaminhada.getStatus()).isEqualTo(STATUS_SOLICITACAO.EM_MANUTENCAO);
        assertThat(encaminhada.getPrioridade()).isEqualTo(PRIORIDADE.URGENTE);

        solicitacaoService.concluir(1L);
        assertThat(emAnalise.getStatus()).isEqualTo(STATUS_SOLICITACAO.CONCLUIDA);

        solicitacaoService.concluir(1L); // idempotente quando já concluída
        assertThatThrownBy(() -> solicitacaoService.encaminharSolicitacao(1L, PRIORIDADE.BAIXA))
                .isInstanceOf(ConflictException.class);

        Solicitacao cancelada = solicitacao(STATUS_SOLICITACAO.CANCELADO);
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
        when(solicitacaoRepository.countByStatusNot(STATUS_SOLICITACAO.CANCELADO)).thenReturn(10L);
        when(solicitacaoRepository.countByStatus(STATUS_SOLICITACAO.EM_ANALISE)).thenReturn(4L);
        when(solicitacaoRepository.countByStatus(STATUS_SOLICITACAO.EM_MANUTENCAO)).thenReturn(3L);
        when(solicitacaoRepository.countByStatus(STATUS_SOLICITACAO.CONCLUIDA)).thenReturn(3L);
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
        Solicitacao solicitacao = solicitacao(STATUS_SOLICITACAO.EM_ANALISE);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(solicitacao));
        when(solicitacaoRepository.save(any(Solicitacao.class))).thenAnswer(i -> i.getArgument(0));

        Solicitacao cancelada = solicitacaoService.cancelarSolicitacao(1L, 99L, true);

        assertThat(cancelada.getStatus()).isEqualTo(STATUS_SOLICITACAO.CANCELADO);
        verify(solicitacaoRepository).save(solicitacao);
    }

    @Test
    void professorCancelaSolicitacaoEmManutencaoComSucesso() {
        Solicitacao solicitacao = solicitacao(STATUS_SOLICITACAO.EM_MANUTENCAO);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(solicitacao));
        when(solicitacaoRepository.save(any(Solicitacao.class))).thenAnswer(i -> i.getArgument(0));

        Solicitacao cancelada = solicitacaoService.cancelarSolicitacao(1L, 99L, true);

        assertThat(cancelada.getStatus()).isEqualTo(STATUS_SOLICITACAO.CANCELADO);
        verify(solicitacaoRepository).save(solicitacao);
    }

    @Test
    void alunoCancelaPropriaSolicitacaoEmAnaliseComSucesso() {
        Solicitacao solicitacao = solicitacaoCompleta();
        solicitacao.setStatus(STATUS_SOLICITACAO.EM_ANALISE);
        solicitacao.setSolicitanteId(10L);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(solicitacao));
        when(solicitacaoRepository.save(any(Solicitacao.class))).thenAnswer(i -> i.getArgument(0));

        Solicitacao cancelada = solicitacaoService.cancelarSolicitacao(1L, 10L, false);

        assertThat(cancelada.getStatus()).isEqualTo(STATUS_SOLICITACAO.CANCELADO);
        verify(solicitacaoRepository).save(solicitacao);
    }

    @Test
    void cancelarRejeitaSolicitacaoJaConcluida() {
        Solicitacao solicitacao = solicitacao(STATUS_SOLICITACAO.CONCLUIDA);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(solicitacao));

        assertThatThrownBy(() -> solicitacaoService.cancelarSolicitacao(1L, 99L, true))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("concluída não pode ser cancelada");

        verify(solicitacaoRepository, never()).save(any());
    }

    @Test
    void cancelarRejeitaSolicitacaoJaCancelada() {
        Solicitacao solicitacao = solicitacao(STATUS_SOLICITACAO.CANCELADO);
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
        solicitacao.setStatus(STATUS_SOLICITACAO.EM_MANUTENCAO);
        when(solicitacaoRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(solicitacao));

        assertThatThrownBy(() -> solicitacaoService.cancelarSolicitacao(1L, 10L, false))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Aluno só pode cancelar solicitações com status em análise");

        verify(solicitacaoRepository, never()).save(any());
    }

    private Solicitacao solicitacao(STATUS_SOLICITACAO status) {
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
                .tipo(CATEGORIA_TECNICA.MECANICA)
                .descricao("Problema no motor")
                .prioridade(PRIORIDADE.ALTA)
                .status(STATUS_SOLICITACAO.EM_ANALISE)
                .criadoEm(LocalDateTime.now())
                .build();
    }
}
