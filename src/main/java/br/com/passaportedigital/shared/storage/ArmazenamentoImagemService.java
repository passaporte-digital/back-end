package br.com.passaportedigital.shared.storage;

import br.com.passaportedigital.shared.exception.ArmazenamentoException;
import br.com.passaportedigital.shared.exception.InvalidDataException;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * Envia imagens para o Cloudinary e devolve a URL pública.
 * O banco guarda só a URL; o arquivo em si fica no Cloudinary.
 *
 * O tipo do arquivo é conferido pelos primeiros bytes (assinatura), e não pelo nome
 * ou pelo Content-Type, que o cliente pode falsificar.
 */
@Service
public class ArmazenamentoImagemService {

    private static final long TAMANHO_MAXIMO_BYTES = 10L * 1024 * 1024;
    private static final String PASTA_RAIZ = "passaporte-digital/";

    private final Cloudinary cloudinary;

    public ArmazenamentoImagemService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    /**
     * @param arquivo imagem enviada pelo front-end
     * @param pasta   subpasta no Cloudinary (ex.: "maquinas", "solicitacoes")
     */
    public ArquivoArmazenado salvar(MultipartFile arquivo, String pasta) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new InvalidDataException("O arquivo não pode ser vazio.");
        }
        if (arquivo.getSize() > TAMANHO_MAXIMO_BYTES) {
            throw new InvalidDataException("O arquivo deve ter no máximo 10 MB.");
        }

        byte[] bytes = lerBytes(arquivo);

        if (!ehImagemSuportada(bytes)) {
            throw new InvalidDataException("Formato inválido. Envie uma imagem JPEG, PNG, WebP ou GIF.");
        }

        try {
            Map<?, ?> resultado = cloudinary.uploader().upload(bytes, ObjectUtils.asMap(
                    "folder", PASTA_RAIZ + pasta,
                    "resource_type", "image"));

            return new ArquivoArmazenado(
                    resultado.get("secure_url").toString(),
                    resultado.get("public_id").toString(),
                    arquivo.getSize());

        } catch (IOException | RuntimeException e) {
            throw new ArmazenamentoException("Não foi possível enviar a imagem agora. Tente novamente.");
        }
    }

    /** Remove uma imagem previamente enviada ao Cloudinary. */
    public void remover(String publicId) {
        if (publicId == null || publicId.isBlank()) {
            throw new InvalidDataException("O identificador do arquivo é obrigatório para removê-lo.");
        }

        try {
            Map<?, ?> resultado = cloudinary.uploader().destroy(publicId, ObjectUtils.asMap(
                    "resource_type", "image"));

            Object estado = resultado.get("result");
            if (!"ok".equals(estado) && !"not found".equals(estado)) {
                throw new ArmazenamentoException("O Cloudinary não confirmou a remoção da imagem.");
            }
        } catch (IOException | RuntimeException e) {
            if (e instanceof ArmazenamentoException armazenamentoException) {
                throw armazenamentoException;
            }
            throw new ArmazenamentoException("Não foi possível remover a imagem do armazenamento.");
        }
    }

    private static byte[] lerBytes(MultipartFile arquivo) {
        try {
            return arquivo.getBytes();
        } catch (IOException e) {
            throw new ArmazenamentoException("Não foi possível ler o arquivo enviado.");
        }
    }

    private static boolean ehImagemSuportada(byte[] b) {
        if (b.length < 12) {
            return false;
        }
        boolean jpeg = (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF;
        boolean png = (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G';
        boolean gif = b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8';
        boolean webp = b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P';
        return jpeg || png || gif || webp;
    }
}
