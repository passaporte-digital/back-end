
package br.com.passaportedigital.maquina.interno.Service;

import br.com.passaportedigital.maquina.interno.Mapper.MaquinaMapper;
import br.com.passaportedigital.maquina.interno.entity.Maquina;
import br.com.passaportedigital.maquina.interno.exception.IdentificadorDuplicadoException;
import br.com.passaportedigital.maquina.interno.repository.MaquinaRepository;
import br.com.passaportedigital.maquina.publico.STATUS_MAQUINA;
import br.com.passaportedigital.maquina.publico.MaquinaContract;
import br.com.passaportedigital.maquina.publico.STATUS_MAQUINA;
import br.com.passaportedigital.maquina.publico.dto.request.MaquinaRequest;
import br.com.passaportedigital.maquina.publico.dto.response.MaquinaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Serviço responsável pelas operações de negócio relacionadas às máquinas.
 * Gerencia o cadastro, a consulta e a atualização dos dados,
 * utilizando o repository para persistência e o mapper para conversão dos DTOs.
 */
@RequiredArgsConstructor
@Service
public class MaquinaService implements MaquinaContract {

    private final MaquinaRepository maquinaRepository;
    private final MaquinaMapper maquinaMapper;

    /**
     * Cadastra uma nova máquina no banco de dados.
     *
     * @param request dados da máquina que será cadastrada
     * @return dados da máquina cadastrada
     */
    public MaquinaResponse save(MaquinaRequest request) {

        Long numero = maquinaRepository.gerarProximoCodigo();

        String codigo = String.format("MAQ-%03d", numero);

        if (maquinaRepository.existsByCodigo(codigo)) {
            throw new IdentificadorDuplicadoException(codigo);
        }

        Maquina maquina = maquinaMapper.toEntity(request, codigo);

        Maquina maquinaSalva = maquinaRepository.save(maquina);

        return maquinaMapper.toResponse(maquinaSalva);
    }

    /**
     * Busca todas as máquinas cadastradas.
     *
     * @return lista de máquinas convertidas para MaquinaResponse
     */
    public List<MaquinaResponse> findALl() {

        return maquinaRepository.findAll().stream()
                .map(maquinaMapper::toResponse)
                .toList();
    }

    /**
     * Busca uma máquina pelo seu identificador.
     *
     * @param id identificador da máquina
     * @return dados da máquina encontrada
     * @throws java.util.NoSuchElementException caso não exista uma máquina com o ID informado
     */
    public MaquinaResponse findById(Long id) {

        Maquina maquina = maquinaRepository.findById(id)
                .orElseThrow();

        return maquinaMapper.toResponse(maquina);
    }

    /**
     * Atualiza os dados de uma máquina existente.
     *
     * @param request novos dados da máquina
     * @param id identificador da máquina que será atualizada
     * @return dados da máquina após a atualização
     * @throws java.util.NoSuchElementException caso não exista uma máquina com o ID informado
     */
    public MaquinaResponse update(MaquinaRequest request, Long id) {

        Maquina maquina = maquinaRepository.findById(id)
                .orElseThrow();

        maquinaMapper.EntityUpdate(request, maquina);

        Maquina maquinaSalvo = maquinaRepository.save(maquina);

        return maquinaMapper.toResponse(maquinaSalvo);
    }

    /**
     * Faz upload de uma imagem para uma pasta local e retorna a URL de acesso.
     *
     * @param arquivo arquivo de imagem enviado pelo front-end
     * @return URL pública da imagem salva
     * @throws IOException em caso de falha ao salvar o arquivo em disco
     */
    public String uploadImagem(MultipartFile arquivo) throws IOException {
        if (arquivo.isEmpty()) {
            throw new IllegalArgumentException("Arquivo não pode ser vazio");
        }

        String nomeOriginal = StringUtils.cleanPath(arquivo.getOriginalFilename());
        String nomeArquivo = UUID.randomUUID().toString() + "_" + nomeOriginal;

        Path diretorio = Paths.get("uploads");
        if (!Files.exists(diretorio)) {
            Files.createDirectories(diretorio);
        }

        Path caminho = diretorio.resolve(nomeArquivo);
        arquivo.transferTo(caminho);

        return "http://localhost:8080/uploads/" + nomeArquivo;
    }

    // --- Implementação do MaquinaContract (Contrato Público entre módulos) ---

    @Override
    public long countEmManutencao() {
        return maquinaRepository.countByStatus(STATUS_MAQUINA.EM_MANUTENCAO);
    }

    @Override
    public long countOperando() {
        return maquinaRepository.countByStatus(STATUS_MAQUINA.OPERANDO);
    }

    @Override
    public Optional<MaquinaResponse> findPublicById(Long id) {
        return maquinaRepository.findById(id).map(maquinaMapper::toResponse);
    }

    @Override
    public boolean existsById(Long id) {
        return maquinaRepository.existsById(id);
    }

    @Override
    public void atualizarStatus(Long id, String status) {
        Maquina maquina = maquinaRepository.findById(id)
                .orElseThrow();

        maquina.setStatus(STATUS_MAQUINA.valueOf(status.trim().toUpperCase()));
        maquinaRepository.save(maquina);
    }
}
