package br.com.passaportedigital.solicitacao.interno.service;

import br.com.passaportedigital.identidade.interno.usuario.UserAccount;
import br.com.passaportedigital.identidade.interno.usuario.UserRepository;
import br.com.passaportedigital.maquina.interno.entity.Maquina;
import br.com.passaportedigital.maquina.interno.repository.MaquinaRepository;
import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.interno.repository.SolicitacaoRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import br.com.passaportedigital.shared.exception.NotFoundException;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SolicitacaoService {

    private final SolicitacaoRepository solicitacaoRepository;
    private final MaquinaRepository maquinaRepository;
    private final UserRepository  userRepository;

    @Transactional
    public Solicitacao registrar(
            Long solicitanteId,
            Long maquinaId,
            String tipo,
            String descricao,
            String prioridade) {

        UserAccount solicitante = userRepository.findById(solicitanteId)
                .orElseThrow(() ->
                        new NotFoundException("Usuário não encontrado."));


        Maquina maquina = maquinaRepository.findById(maquinaId)
                .orElseThrow(() ->
                        new NotFoundException("Máquina não encontrada."));


        Solicitacao solicitacao = Solicitacao.builder()
                .solicitante(solicitante)
                .maquina(maquina)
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
            String prioridade){
        Solicitacao solicitacao = solicitacaoRepository.findById(solicitacaoId)
                .orElseThrow(() ->
                        new NotFoundException("Solicitação não encontrada"));

        solicitacao.setPrioridade(prioridade);
        solicitacao.setStatus("Em manutenção");

        return solicitacaoRepository.save(solicitacao);
    }

    @Transactional
    public Solicitacao concluir(Long solicitacaoId){
        Solicitacao solicitacao = buscarPorId(solicitacaoId);

        solicitacao.setStatus("Concluída");

        return solicitacaoRepository.save(solicitacao);
    }

    public Solicitacao buscarPorId(Long solicitacaoId){
        return solicitacaoRepository.findById(solicitacaoId)
                .orElseThrow(() ->
                        new NotFoundException("Solicitação não encontrada"));
    }

    public List<Solicitacao> listarTodas(){
        return solicitacaoRepository.findAll();
    }

    public List<Solicitacao> listarPorSolicitante(Long solicitanteId) {
        return solicitacaoRepository.findBySolicitanteId(solicitanteId);
    }

}
