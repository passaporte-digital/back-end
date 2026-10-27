package br.com.passaportedigital.maquina.interno.controller;

import br.com.passaportedigital.maquina.interno.Service.MaquinaService;
import br.com.passaportedigital.maquina.publico.dto.request.MaquinaRequest;
import br.com.passaportedigital.maquina.publico.dto.response.MaquinaResponse;
import br.com.passaportedigital.maquina.publico.dto.response.UploadResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;

import java.io.IOException;
import java.util.List;


@RestController
@RequestMapping("/maquinas")
@RequiredArgsConstructor
@Tag(name = "Máquinas", description = "Endpoints para gerenciamento de máquinas")
@Validated
public class MaquinaController {

    private final MaquinaService maquinaService;

    @PostMapping
    @PreAuthorize("hasRole('PROFESSOR')")
    @Operation(
            summary = "Cadastra máquina",
            description = "Cadastra uma nova máquina no sistema."
    )
    @ApiResponse(responseCode = "201", description = "Máquina cadastrada com sucesso")
    public ResponseEntity<MaquinaResponse> save(
            @Valid @RequestBody MaquinaRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(maquinaService.save(request));
    }

    @GetMapping
    @Operation(
            summary = "Listar máquinas",
            description = "Retorna todas as máquinas cadastradas."
    )
    @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    public ResponseEntity<List<MaquinaResponse>> findAll() {

        return ResponseEntity.ok(maquinaService.findALl());
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar máquina por ID",
            description = "Busca uma máquina pelo seu identificador."
    )
    @ApiResponse(responseCode = "200", description = "Máquina encontrada")
    @ApiResponse(responseCode = "404", description = "Máquina não encontrada")
    public ResponseEntity<MaquinaResponse> findById(
            @Parameter(description = "ID da máquina", example = "1")
            @PathVariable Long id) {

        return ResponseEntity.ok(maquinaService.findById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PROFESSOR')")
    @Operation(
            summary = "Atualizar máquina",
            description = "Atualiza os dados de uma máquina existente."
    )
    @ApiResponse(responseCode = "200", description = "Máquina atualizada com sucesso")
    @ApiResponse(responseCode = "404", description = "Máquina não encontrada")
    public ResponseEntity<MaquinaResponse> update(
            @Parameter(description = "ID da máquina", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody MaquinaRequest request) {

        return ResponseEntity.ok(maquinaService.update(request, id));
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PROFESSOR')")
    @Operation(
            summary = "Faz upload de imagem da máquina",
            description = "Envia uma imagem para o servidor e retorna a URL de acesso."
    )
    @ApiResponse(responseCode = "200", description = "Upload realizado com sucesso")
    @ApiResponse(responseCode = "400", description = "Arquivo inválido")
    public ResponseEntity<UploadResponse> uploadImagem(
            @RequestParam("arquivo") MultipartFile arquivo) throws IOException {

        String url = maquinaService.uploadImagem(arquivo);
        return ResponseEntity.ok(new UploadResponse(url));
    }

}
