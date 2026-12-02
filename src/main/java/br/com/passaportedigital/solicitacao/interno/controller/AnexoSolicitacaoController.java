package br.com.passaportedigital.solicitacao.interno.controller;

import br.com.passaportedigital.shared.config.SwaggerConfig;
import br.com.passaportedigital.solicitacao.interno.service.AnexoSolicitacaoService;
import br.com.passaportedigital.solicitacao.publico.dto.response.AnexoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/solicitacoes/{solicitacaoId}/anexos")
@RequiredArgsConstructor
@SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
@Tag(name = "Anexos de solicitação", description = "Fotos anexadas às solicitações de manutenção")
public class AnexoSolicitacaoController {

    private final AnexoSolicitacaoService anexoService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ALUNO')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Anexar foto à solicitação",
            description = "Envia a imagem ao Cloudinary e guarda a URL vinculada à solicitação.")
    public AnexoResponse anexar(
            @PathVariable Long solicitacaoId,
            @RequestParam("arquivo") MultipartFile arquivo,
            @AuthenticationPrincipal Jwt jwt) {

        return anexoService.anexar(solicitacaoId, Long.valueOf(jwt.getSubject()), arquivo);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ALUNO', 'PROFESSOR')")
    @Operation(summary = "Listar anexos da solicitação")
    public List<AnexoResponse> listar(
            @PathVariable Long solicitacaoId,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication) {

        boolean professor = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_PROFESSOR".equals(a.getAuthority()));

        return anexoService.listar(solicitacaoId, Long.valueOf(jwt.getSubject()), professor);
    }
}
