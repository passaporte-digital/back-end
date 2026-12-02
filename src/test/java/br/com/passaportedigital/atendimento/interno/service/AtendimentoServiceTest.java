package br.com.passaportedigital.atendimento.interno.service;

import br.com.passaportedigital.atendimento.interno.entity.Atendimento;
import br.com.passaportedigital.atendimento.interno.mapper.AtendimentoMapper;
import br.com.passaportedigital.atendimento.interno.repository.AtendimentoRepository;
import br.com.passaportedigital.atendimento.publico.enums.StatusAtendimento;
import br.com.passaportedigital.atendimento.publico.dto.request.AtendimentoRequest;
import br.com.passaportedigital.atendimento.publico.dto.request.EncaminharSolicitacaoRequest;
import br.com.passaportedigital.atendimento.publico.dto.response.AtendimentoResponse;
import br.com.passaportedigital.identidade.publico.IdentityContract;
import br.com.passaportedigital.identidade.publico.enums.Role;
import br.com.passaportedigital.identidade.publico.dto.response.UserDto;
import br.com.passaportedigital.maquina.publico.MaquinaContract;
import br.com.passaportedigital.maquina.publico.enums.StatusMaquina;
import br.com.passaportedigital.shared.exception.ConflictException;
import br.com.passaportedigital.shared.exception.InvalidDataException;
import br.com.passaportedigital.solicitacao.publico.enums.CategoriaTecnica;
import br.com.passaportedigital.solicitacao.publico.enums.Prioridade;
import br.com.passaportedigital.solicitacao.publico.SolicitacaoContract;
import br.com.passaportedigital.solicitacao.publico.enums.StatusSolicitacao;
import br.com.passaportedigital.solicitacao.publico.dto.response.SolicitacaoResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AtendimentoServiceTest {

    private static final Long PROFESSOR_ID = 7L;
    private static final Long SOLICITACAO_ID = 12L;
    private static final Long MAQUINA_ID = 23L;

    @Mock AtendimentoRepository atendimentoRepository;
    @Spy AtendimentoMapper atendimentoMapper = new AtendimentoMapper();
    @Mock IdentityContract identityContract;
    @Mock SolicitacaoContract solicitacaoContract;
    @Mock MaquinaContract maquinaContract;

    @InjectMocks AtendimentoService atendimentoService;

    @Test
    void criarComMaquinaEmManutencaoMantemAtendimentoAberto() {
        prepararDependenciasDeCriacao();

        var resultado = atendimentoService.criar(
                request(StatusAtendimento.CONCLUIDO, LocalDateTime.now(), StatusMaquina.EM_MANUTENCAO),
                PROFESSOR_ID);

        assertThat(resultado.status()).isEqualTo(StatusAtendimento.EM_ANDAMENTO);
        assertThat(resultado.dataFim()).isNull();
        verify(maquinaContract).atualizarStatus(MAQUINA_ID, StatusMaquina.EM_MANUTENCAO);
        verify(solicitacaoContract).reabrirParaManutencao(SOLICITACAO_ID);
        verify(solicitacaoContract, never()).concluir(SOLICITACAO_ID);
    }

    @Test
    void criarComMaquinaParadaMantemAtendimentoAbertoMesmoSemDataFim() {
        prepararDependenciasDeCriacao();

        var resultado = atendimentoService.criar(
                request(StatusAtendimento.CONCLUIDO, null, StatusMaquina.PARADA),
                PROFESSOR_ID);

        assertThat(resultado.status()).isEqualTo(StatusAtendimento.EM_ANDAMENTO);
        assertThat(resultado.dataFim()).isNull();
        verify(maquinaContract).atualizarStatus(MAQUINA_ID, StatusMaquina.PARADA);
        verify(solicitacaoContract).reabrirParaManutencao(SOLICITACAO_ID);
        verify(solicitacaoContract, never()).concluir(SOLICITACAO_ID);
    }

    @Test
    void criarRejeitaAtendimentoQuandoConstraintDeUnicidadeEViolada() {
        autorizarProfessor();
        when(atendimentoRepository.existsBySolicitacaoId(SOLICITACAO_ID)).thenReturn(false);
        when(solicitacaoContract.findById(SOLICITACAO_ID)).thenReturn(Optional.of(solicitacaoConcluida()));
        when(atendimentoRepository.save(any(Atendimento.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate key"));


        assertThatThrownBy(() -> atendimentoService.criar(
                request(StatusAtendimento.EM_ANDAMENTO, null, StatusMaquina.OPERANDO), PROFESSOR_ID))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Já existe um atendimento para esta solicitação");


        verify(maquinaContract, never()).atualizarStatus(any(), any());
    }

    @Test
    void criarIniciaAtendimentoEmAndamentoComMaquinaOperando() {
        prepararDependenciasDeCriacao();

        var resultado = atendimentoService.criar(
                request(StatusAtendimento.EM_ANDAMENTO, null, StatusMaquina.OPERANDO),
                PROFESSOR_ID);

        assertThat(resultado.status()).isEqualTo(StatusAtendimento.EM_ANDAMENTO);
        assertThat(resultado.dataFim()).isNull();
        verify(maquinaContract).atualizarStatus(MAQUINA_ID, StatusMaquina.OPERANDO);
        verify(solicitacaoContract, never()).reabrirParaManutencao(SOLICITACAO_ID);
        verify(solicitacaoContract, never()).concluir(SOLICITACAO_ID);
    }

    @Test
    void criarRejeitaSegundoAtendimentoParaSolicitacao() {
        autorizarProfessor();
        when(atendimentoRepository.existsBySolicitacaoId(SOLICITACAO_ID)).thenReturn(true);

        assertThatThrownBy(() -> atendimentoService.criar(
                request(StatusAtendimento.EM_ANDAMENTO, null, StatusMaquina.EM_MANUTENCAO), PROFESSOR_ID))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Já existe um atendimento para esta solicitação");

        verify(atendimentoRepository, never()).save(any(Atendimento.class));
        verify(maquinaContract, never()).atualizarStatus(any(), any());
    }

    @Test
    void atualizarConcluiAtendimentoComDataFimPassada() {
        Atendimento atendimento = atendimentoEmAndamento();
        when(atendimentoRepository.findById(3L)).thenReturn(Optional.of(atendimento));
        when(atendimentoRepository.save(any(Atendimento.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(solicitacaoContract.findById(SOLICITACAO_ID)).thenReturn(Optional.of(solicitacaoConcluida()));

        var resultado = atendimentoService.atualizar(
                3L, request(StatusAtendimento.CONCLUIDO, LocalDateTime.now().minusMinutes(1), StatusMaquina.OPERANDO));

        assertThat(resultado.status()).isEqualTo(StatusAtendimento.CONCLUIDO);
        assertThat(resultado.dataFim()).isNotNull().isBeforeOrEqualTo(LocalDateTime.now());
        verify(maquinaContract).atualizarStatus(MAQUINA_ID, StatusMaquina.OPERANDO);
        verify(solicitacaoContract).concluir(SOLICITACAO_ID);
    }

    @Test
    void atualizarRejeitaDataFimFutura() {
        Atendimento atendimento = atendimentoEmAndamento();
        when(atendimentoRepository.findById(3L)).thenReturn(Optional.of(atendimento));

        assertThatThrownBy(() -> atendimentoService.atualizar(
                3L, request(StatusAtendimento.CONCLUIDO, LocalDateTime.now().plusMinutes(5), StatusMaquina.OPERANDO)))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("não pode estar no futuro");

        verify(atendimentoRepository, never()).save(any(Atendimento.class));
        verify(maquinaContract, never()).atualizarStatus(any(), any());
    }

    @Test
    void atualizarParecerComMaquinaParadaReabreAtendimentoConcluido() {
        Atendimento atendimento = Atendimento.builder()
                .id(3L)
                .solicitacaoId(SOLICITACAO_ID)
                .professorId(PROFESSOR_ID)
                .dataInicio(LocalDateTime.now().minusDays(1))
                .dataFim(LocalDateTime.now().minusHours(1))
                .nomeResponsavel("Responsável")
                .prioridade(Prioridade.ALTA)
                .categoriaTecnica(CategoriaTecnica.ELETRICA)
                .status(StatusAtendimento.CONCLUIDO)
                .parecerTecnico("Parecer anterior")
                .acoesPreventivas("Prevenção anterior")
                .acoesCorretivas("Correção anterior")
                .statusMaquina(StatusMaquina.OPERANDO)
                .build();
        when(atendimentoRepository.findById(3L)).thenReturn(Optional.of(atendimento));
        when(atendimentoRepository.save(any(Atendimento.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(solicitacaoContract.findById(SOLICITACAO_ID)).thenReturn(Optional.of(solicitacaoConcluida()));

        var resultado = atendimentoService.atualizar(
                3L, request(StatusAtendimento.CONCLUIDO, LocalDateTime.now(), StatusMaquina.PARADA));

        assertThat(resultado.status()).isEqualTo(StatusAtendimento.EM_ANDAMENTO);
        assertThat(resultado.dataFim()).isNull();
        verify(maquinaContract).atualizarStatus(MAQUINA_ID, StatusMaquina.PARADA);
        verify(solicitacaoContract).reabrirParaManutencao(SOLICITACAO_ID);
        verify(solicitacaoContract, never()).concluir(SOLICITACAO_ID);
    }

    @Test
    void atualizarRejeitaReabrirConcluidoComMaquinaOperando() {
        Atendimento atendimento = Atendimento.builder()
                .id(3L)
                .solicitacaoId(SOLICITACAO_ID)
                .professorId(PROFESSOR_ID)
                .dataInicio(LocalDateTime.now().minusDays(1))
                .dataFim(LocalDateTime.now().minusHours(1))
                .nomeResponsavel("Responsável")
                .prioridade(Prioridade.ALTA)
                .categoriaTecnica(CategoriaTecnica.ELETRICA)
                .status(StatusAtendimento.CONCLUIDO)
                .parecerTecnico("Parecer anterior")
                .acoesPreventivas("Prevenção anterior")
                .acoesCorretivas("Correção anterior")
                .statusMaquina(StatusMaquina.OPERANDO)
                .build();
        when(atendimentoRepository.findById(3L)).thenReturn(Optional.of(atendimento));

        assertThatThrownBy(() -> atendimentoService.atualizar(
                3L, request(StatusAtendimento.EM_ANDAMENTO, null, StatusMaquina.OPERANDO)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("só pode ser reaberto se a máquina não estiver operando");

        verify(atendimentoRepository, never()).save(any(Atendimento.class));
        verify(maquinaContract, never()).atualizarStatus(any(), any());
    }

    @Test
    void criarRejeitaConclusaoSemDataFimQuandoMaquinaEstaOperando() {
        autorizarProfessor();

        assertThatThrownBy(() -> atendimentoService.criar(
                request(StatusAtendimento.CONCLUIDO, null, StatusMaquina.OPERANDO), PROFESSOR_ID))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("data de conclusão é obrigatória");

        verify(atendimentoRepository, never()).save(any(Atendimento.class));
    }

    @Test
    void criarRejeitaSolicitacaoCancelada() {
        autorizarProfessor();
        when(atendimentoRepository.existsBySolicitacaoId(SOLICITACAO_ID)).thenReturn(false);
        when(solicitacaoContract.findById(SOLICITACAO_ID)).thenReturn(Optional.of(new SolicitacaoResponse(
                SOLICITACAO_ID, "SOL-2026-0012", 19L, MAQUINA_ID, CategoriaTecnica.ELETRICA,
                "Problema elétrico", Prioridade.ALTA, StatusSolicitacao.CANCELADO,
                LocalDateTime.now().minusDays(1), null)));

        assertThatThrownBy(() -> atendimentoService.criar(
                request(StatusAtendimento.EM_ANDAMENTO, null, StatusMaquina.OPERANDO), PROFESSOR_ID))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("solicitação cancelada");

        verify(atendimentoRepository, never()).save(any(Atendimento.class));
        verify(maquinaContract, never()).atualizarStatus(any(), any());
    }

    @Test
    void encaminharAtualizaSolicitacaoEMaquinaParaManutencao() {
        autorizarProfessor();
        when(solicitacaoContract.findById(SOLICITACAO_ID)).thenReturn(Optional.of(solicitacaoConcluida()));
        when(atendimentoRepository.findFirstBySolicitacaoIdOrderByDataInicioDesc(SOLICITACAO_ID))
                .thenReturn(Optional.empty());
        when(atendimentoRepository.save(any(Atendimento.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var resultado = atendimentoService.encaminhar(
                new EncaminharSolicitacaoRequest(SOLICITACAO_ID, Prioridade.URGENTE, CategoriaTecnica.ELETRICA, "Carlos"),
                PROFESSOR_ID);

        assertThat(resultado.status()).isEqualTo(StatusAtendimento.EM_ANDAMENTO);
        assertThat(resultado.statusMaquina()).isEqualTo(StatusMaquina.EM_MANUTENCAO);
        assertThat(resultado.nomeResponsavel()).isEqualTo("Carlos");
        verify(solicitacaoContract).encaminhar(SOLICITACAO_ID, Prioridade.URGENTE);
        verify(maquinaContract).atualizarStatus(MAQUINA_ID, StatusMaquina.EM_MANUTENCAO);
    }

    @Test
    void findNomesResponsaveisEmLoteSelecionaMaisRecentePorSolicitacao() {
        when(atendimentoRepository.findResponsaveisPorSolicitacaoIds(List.of(1L, 2L)))
                .thenReturn(List.of(
                        new Object[]{1L, "Mais Recente"},
                        new Object[]{1L, "Mais Antigo"},
                        new Object[]{2L, "Outro Técnico"}
                ));

        Map<Long, String> mapa = atendimentoService
                .findNomesResponsaveisMaisRecentesPorSolicitacaoIds(List.of(1L, 2L));

        assertThat(mapa).containsExactlyInAnyOrderEntriesOf(Map.of(
                1L, "Mais Recente",
                2L, "Outro Técnico"
        ));
        assertThat(atendimentoService.findNomesResponsaveisMaisRecentesPorSolicitacaoIds(List.of())).isEmpty();
    }

    private void prepararDependenciasDeCriacao() {
        autorizarProfessor();
        when(atendimentoRepository.existsBySolicitacaoId(SOLICITACAO_ID)).thenReturn(false);
        when(atendimentoRepository.save(any(Atendimento.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(solicitacaoContract.findById(SOLICITACAO_ID)).thenReturn(Optional.of(solicitacaoConcluida()));
    }

    private Atendimento atendimentoEmAndamento() {
        return Atendimento.builder()
                .id(3L)
                .solicitacaoId(SOLICITACAO_ID)
                .professorId(PROFESSOR_ID)
                .dataInicio(LocalDateTime.now().minusDays(1))
                .nomeResponsavel("Responsável")
                .prioridade(Prioridade.ALTA)
                .categoriaTecnica(CategoriaTecnica.ELETRICA)
                .status(StatusAtendimento.EM_ANDAMENTO)
                .parecerTecnico("Parecer anterior")
                .acoesPreventivas("Prevenção anterior")
                .acoesCorretivas("Correção anterior")
                .statusMaquina(StatusMaquina.EM_MANUTENCAO)
                .build();
    }

    private void autorizarProfessor() {
        when(identityContract.findById(PROFESSOR_ID)).thenReturn(Optional.of(
                new UserDto(PROFESSOR_ID, "professor@exemplo.com", "Professor", Role.PROFESSOR, null, null)));
    }

    private AtendimentoRequest request(
            StatusAtendimento status,
            LocalDateTime dataFim,
            StatusMaquina statusMaquina) {
        return new AtendimentoRequest(
                SOLICITACAO_ID,
                dataFim,
                "Responsável",
                Prioridade.ALTA,
                CategoriaTecnica.ELETRICA,
                status,
                "Parecer técnico",
                "Ação preventiva",
                "Ação corretiva",
                statusMaquina
        );
    }

    private SolicitacaoResponse solicitacaoConcluida() {
        return new SolicitacaoResponse(
                SOLICITACAO_ID,
                "SOL-2026-0012",
                19L,
                MAQUINA_ID,
                CategoriaTecnica.ELETRICA,
                "Problema elétrico",
                Prioridade.ALTA,
                StatusSolicitacao.CONCLUIDA,
                LocalDateTime.now().minusDays(1),
                "Marcos"
        );
    }
}
