package br.com.passaportedigital.solicitacao.interno.service;

import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.interno.repository.SolicitacaoRepository;
import br.com.passaportedigital.solicitacao.publico.dto.SolicitacaoContract;
import br.com.passaportedigital.solicitacao.publico.dto.SolicitacaoDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SolicitacaoContractImpl implements SolicitacaoContract {

    private final SolicitacaoRepository solicitacaoRepository;

    @Override
    public Optional<SolicitacaoDto> findById(Long solicitacaoId) {
        return solicitacaoRepository.findById(solicitacaoId)
                .map(this::converterParaDto);
    }

    @Override
    public List<SolicitacaoDto> findBySolicitanteId(Long solicitanteId) {
        return solicitacaoRepository.findBySolicitanteId(solicitanteId)
                .stream()
                .map(this::converterParaDto)
                .toList();
    }

    private SolicitacaoDto converterParaDto(Solicitacao solicitacao) {
        return new SolicitacaoDto(
                solicitacao.getId(),
                solicitacao.getNumero(),
                solicitacao.getSolicitante().getId(),
                solicitacao.getMaquina().getId(),
                solicitacao.getTipo(),
                solicitacao.getDescricao(),
                solicitacao.getPrioridade(),
                solicitacao.getStatus(),
                solicitacao.getCriadoEm()
        );
    }
}
