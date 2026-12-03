package br.com.passaportedigital.shared.storage;

import br.com.passaportedigital.shared.exception.ArmazenamentoException;
import br.com.passaportedigital.shared.exception.InvalidDataException;
import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArmazenamentoImagemServiceTest {

    @Mock
    private Cloudinary cloudinary;

    @Mock
    private Uploader uploader;

    private ArmazenamentoImagemService service;

    @BeforeEach
    void setUp() {
        service = new ArmazenamentoImagemService(cloudinary);
    }

    @Test
    void salvarRejeitaArquivoNuloOuVazio() {
        MockMultipartFile vazio = new MockMultipartFile("arquivo", "vazio.jpg", "image/jpeg", new byte[0]);

        assertThatThrownBy(() -> service.salvar(null, "maquinas"))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("não pode ser vazio");
        assertThatThrownBy(() -> service.salvar(vazio, "maquinas"))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("não pode ser vazio");

        verifyNoInteractions(cloudinary);
    }

    @Test
    void salvarRejeitaArquivoAcimaDeDezMegabytes() {
        MultipartFile grande = mock(MultipartFile.class);
        when(grande.isEmpty()).thenReturn(false);
        when(grande.getSize()).thenReturn(10L * 1024 * 1024 + 1);

        assertThatThrownBy(() -> service.salvar(grande, "maquinas"))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("no máximo 10 MB");

        verifyNoInteractions(cloudinary);
    }

    @Test
    void salvarRejeitaAssinaturaDeBytesInvalida() {
        byte[] textoFalso = "<html>nao-eh-imagem</html>".getBytes();
        MockMultipartFile arquivo = new MockMultipartFile("arquivo", "foto.jpg", "image/jpeg", textoFalso);

        assertThatThrownBy(() -> service.salvar(arquivo, "maquinas"))
                .isInstanceOf(InvalidDataException.class)
                .hasMessageContaining("Formato inválido");

        verifyNoInteractions(cloudinary);
    }

    @ParameterizedTest
    @MethodSource("assinaturasValidas")
    void salvarEnviaImagensComMagicBytesSuportados(byte[] conteudo) throws Exception {
        when(cloudinary.uploader()).thenReturn(uploader);
        when(uploader.upload(any(byte[].class), anyMap())).thenReturn(Map.of(
                "secure_url", "https://cdn.exemplo/img.png",
                "public_id", "passaporte-digital/maquinas/img"
        ));
        MockMultipartFile arquivo = new MockMultipartFile("arquivo", "imagem.bin", "application/octet-stream", conteudo);

        ArquivoArmazenado resultado = service.salvar(arquivo, "maquinas");

        assertThat(resultado.url()).isEqualTo("https://cdn.exemplo/img.png");
        assertThat(resultado.publicId()).isEqualTo("passaporte-digital/maquinas/img");
        assertThat(resultado.tamanhoBytes()).isEqualTo(conteudo.length);
        verify(uploader).upload(eq(conteudo), anyMap());
    }

    @Test
    void salvarEncapsulaFalhaDoCloudinaryEmArmazenamentoException() throws Exception {
        byte[] jpeg = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0, 0, 0, 0, 0, 0, 0, 0, 0};
        MockMultipartFile arquivo = new MockMultipartFile("arquivo", "foto.jpg", "image/jpeg", jpeg);
        when(cloudinary.uploader()).thenReturn(uploader);
        when(uploader.upload(any(byte[].class), anyMap())).thenThrow(new IOException("timeout"));

        assertThatThrownBy(() -> service.salvar(arquivo, "maquinas"))
                .isInstanceOf(ArmazenamentoException.class)
                .hasMessageContaining("Não foi possível enviar a imagem");
    }

    @Test
    void removerValidaPublicIdETrataRespostasDoCloudinary() throws Exception {
        assertThatThrownBy(() -> service.remover(" "))
                .isInstanceOf(InvalidDataException.class);

        when(cloudinary.uploader()).thenReturn(uploader);
        when(uploader.destroy(eq("img-1"), anyMap())).thenReturn(Map.of("result", "ok"));
        when(uploader.destroy(eq("img-2"), anyMap())).thenReturn(Map.of("result", "not found"));
        when(uploader.destroy(eq("img-3"), anyMap())).thenReturn(Map.of("result", "error"));

        service.remover("img-1");
        service.remover("img-2");

        assertThatThrownBy(() -> service.remover("img-3"))
                .isInstanceOf(ArmazenamentoException.class)
                .hasMessageContaining("não confirmou a remoção");
    }

    static Stream<byte[]> assinaturasValidas() {
        return Stream.of(
                new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                new byte[]{(byte) 0x89, 'P', 'N', 'G', 0, 0, 0, 0, 0, 0, 0, 0},
                new byte[]{'G', 'I', 'F', '8', '9', 'a', 0, 0, 0, 0, 0, 0},
                new byte[]{'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P'}
        );
    }
}
