package br.com.passaportedigital.maquina.publico.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resposta do upload de imagem")
public record UploadResponse(
        @Schema(
                description = "URL da imagem salva",
                example = "http://localhost:8080/uploads/abc123.jpg"
        )
        String url
) {}
