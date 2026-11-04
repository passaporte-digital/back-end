package br.com.passaportedigital.shared.storage;

/**
 * Resultado de um upload: o endereço público da imagem, o identificador dela no
 * Cloudinary e o tamanho em bytes.
 */
public record ArquivoArmazenado(String url, String publicId, long tamanhoBytes) {
}
