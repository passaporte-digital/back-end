package br.com.passaportedigital.solicitacao.interno.controller;

import br.com.passaportedigital.solicitacao.interno.dto.RegistrarSolicitacaoRequest;
import br.com.passaportedigital.solicitacao.interno.dto.SolicitacaoResponse;
import br.com.passaportedigital.solicitacao.interno.entity.Solicitacao;
import br.com.passaportedigital.solicitacao.interno.service.SolicitacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/solicitacoes")
@RequiredArgsConstructor
public class SolicitacoesController {

    private final SolicitacaoService solicitacaoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitacaoResponse registrar(
            @Valid @RequestBody RegistrarSolicitacaoRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        Long solicitanteId = Long.valueOf(jwt.getSubject());

        var solicitacao = solicitacaoService.registrar(
                solicitanteId,
                request.maquinaId(),
                request.tipo(),
                request.descricao(),
                request.prioridade()
        );

        return SolicitacaoResponse.from(solicitacao);
    }

    @GetMapping
    public List<SolicitacaoResponse> listarTodas(){
        return solicitacaoService.listarTodas()
                .stream()
                .map(SolicitacaoResponse::from)
                .toList();
    }
}
