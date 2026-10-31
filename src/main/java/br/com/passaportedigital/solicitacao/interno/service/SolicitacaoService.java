package br.com.passaportedigital.solicitacao.interno.service;

import br.com.passaportedigital.identidade.publico.IdentityContract;
import br.com.passaportedigital.maquina.publico.MaquinaContract;
import br.com.passaportedigital.shared.exception.NotFoundException;
import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.interno.repository.SolicitacaoRepository;
import br.com.passaportedigital.solicitacao.publico.SolicitacaoContract;
import br.com.passaportedigital.solicitacao.publico.SolicitacaoMensalDto;
import br.com.passaportedigital.solicitacao.publico.SolicitacaoResponse;
import jakarta.transaction.Transactional;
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

    @Transactional
    public Solicitacao registrar(
            Long solicitanteId,
            Long maquinaId,
            String tipo,
            String descricao,
            String prioridade) {

        identityContract.findById(solicitanteId)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado."));

        if (!maquinaContract.existsById(maquinaId)) {
            throw new NotFoundException("Máquina não encontrada.");
        }

        Solicitacao solicitacao = Solicitacao.builder()
                .solicitanteId(solicitanteId)
                .maquinaId(maquinaId)
                .tipo(tipo)
                .descricao(descricao)
                .prioridade(prioridade)
                .status("Em análise")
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
    public Solicitacao encaminhar(
            Long solicitacaoId,
            String prioridade) {
        Solicitacao solicitacao = solicitacaoRepository.findById(solicitacaoId)
                .orElseThrow(() -> new NotFoundException("Solicitação não encontrada"));

        solicitacao.setPrioridade(prioridade);
        solicitacao.setStatus("Em manutenção");

        return solicitacaoRepository.save(solicitacao);
    }

<<<<<<< Updated upstream
    public Solicitacao buscarPorId(Long solicitacaoId){
=======
    @Transactional
    public Solicitacao concluir(Long solicitacaoId) {
        Solicitacao solicitacao = buscarPorId(solicitacaoId);
        solicitacao.setStatus("Concluída");
        return solicitacaoRepository.save(solicitacao);
    }

    public Solicitacao buscarPorId(Long solicitacaoId) {
>>>>>>> Stashed changes
        return solicitacaoRepository.findById(solicitacaoId)
                .orElseThrow(() -> new NotFoundException("Solicitação não encontrada"));
    }

    public List<Solicitacao> listarTodas() {
        return solicitacaoRepository.findAll();
    }

    public List<Solicitacao> listarPorSolicitante(Long solicitanteId) {
        return solicitacaoRepository.findBySolicitanteId(solicitanteId);
    }

    // --- Implementação do SolicitacaoContract (Contrato Público para outros módulos) ---

    @Override
    public long countTotal() {
        return solicitacaoRepository.count();
    }

    @Override
    public long countEmAnalise() {
        return solicitacaoRepository.countByStatusIgnoreCase("Em análise");
    }

    @Override
    public long countEmManutencao() {
        return solicitacaoRepository.countByStatusIgnoreCase("Em manutenção");
    }

    @Override
    public long countConcluidas() {
        return solicitacaoRepository.countByStatusIgnoreCase("Concluída");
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
        return solicitacaoRepository.findById(id).map(SolicitacaoResponse::from);
    }
}
