package br.com.passaportedigital;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Aplicação principal. Antes de iniciar o Spring, carrega o arquivo .env
 * (se existir) e define as propriedades do sistema, para que placeholders como
 * ${CLOUDINARY_CLOUD_NAME} sejam resolvidos pelo application.properties.
 */
@SpringBootApplication
public class PassaporteDigitalApplication {

    public static void main(String[] args) {
        carregarDotEnv();
        SpringApplication.run(PassaporteDigitalApplication.class, args);
    }

    private static void carregarDotEnv() {
        Path env = Paths.get(".env");
        if (!Files.exists(env)) {
            return;
        }
        try (BufferedReader leitor = new BufferedReader(new FileReader(env.toFile()))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                linha = linha.trim();
                if (linha.isEmpty() || linha.startsWith("#")) {
                    continue;
                }
                int indiceIgual = linha.indexOf('=');
                if (indiceIgual <= 0) {
                    continue;
                }
                String chave = linha.substring(0, indiceIgual).trim();
                String valor = linha.substring(indiceIgual + 1).trim();
                // Remove aspas ao redor do valor, se houver
                if (valor.startsWith("\"") && valor.endsWith("\"")) {
                    valor = valor.substring(1, valor.length() - 1);
                }
                // Só define se ainda não estiver definido (variável de ambiente tem prioridade)
                if (System.getProperty(chave) == null && System.getenv(chave) == null) {
                    System.setProperty(chave, valor);
                }
            }
        } catch (IOException e) {
            System.err.println("Aviso: não foi possível ler o arquivo .env: " + e.getMessage());
        }
    }

}
