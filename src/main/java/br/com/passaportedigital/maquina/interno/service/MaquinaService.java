package br.com.passaportedigital.maquina.interno.service;


import br.com.passaportedigital.maquina.interno.mapper.MaquinaMapper;
import br.com.passaportedigital.maquina.interno.entity.Maquina;
import br.com.passaportedigital.maquina.interno.exception.IdentificadorDuplicadoException;
import br.com.passaportedigital.maquina.interno.repository.MaquinaRepository;
import br.com.passaportedigital.maquina.publico.MaquinaContract;
import br.com.passaportedigital.maquina.publico.enums.StatusMaquina;
import br.com.passaportedigital.maquina.publico.dto.request.MaquinaRequest;
import br.com.passaportedigital.maquina.publico.dto.response.MaquinaResponse;
import br.com.passaportedigital.shared.exception.InvalidDataException;
import br.com.passaportedigital.shared.exception.NotFoundException;
import br.com.passaportedigital.shared.storage.ArmazenamentoImagemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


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
    private final ArmazenamentoImagemService armazenamentoImagem;


    /**
     * Cadastra uma nova máquina no banco de dados.
     *
     * @param request dados da máquina que será cadastrada
     * @return dados da máquina cadastrada
     */
    @Transactional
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
    @Transactional(readOnly = true)
    public List<MaquinaResponse> findAll() {


        return maquinaRepository.findAll().stream()
                .map(maquinaMapper::toResponse)
                .toList();
    }


    /**
     * Busca uma máquina pelo seu identificador.
     *
     * @param id identificador da máquina
     * @return dados da máquina encontrada
     * @throws NotFoundException caso não exista uma máquina com o ID informado
     */
    @Transactional(readOnly = true)
    public MaquinaResponse findById(Long id) {

        Maquina maquina = maquinaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Máquina não encontrada"));

        return maquinaMapper.toResponse(maquina);
    }


    /**
     * Atualiza os dados de uma máquina existente.
     *
     * @param request novos dados da máquina
     * @param id identificador da máquina que será atualizada
     * @return dados da máquina após a atualização
     * @throws NotFoundException caso não exista uma máquina com o ID informado
     */
    @Transactional
    public MaquinaResponse update(MaquinaRequest request, Long id) {


        Maquina maquina = maquinaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Máquina não encontrada"));

        maquinaMapper.updateEntity(request, maquina);


        Maquina maquinaSalvo = maquinaRepository.save(maquina);


        return maquinaMapper.toResponse(maquinaSalvo);
    }


    /**
     * Envia a imagem da máquina para o Cloudinary e retorna a URL pública.
     * O front guarda essa URL no campo urlFoto ao cadastrar/atualizar a máquina.
     *
     * @param arquivo arquivo de imagem enviado pelo front-end
     * @return URL pública da imagem salva no Cloudinary
     */
    public String uploadImagem(MultipartFile arquivo) {
        return armazenamentoImagem.salvar(arquivo, "maquinas").url();
    }


    // --- Implementação do MaquinaContract (Contrato Público entre módulos) ---


    @Transactional(readOnly = true)
    @Override
    public long countEmManutencao() {
        return maquinaRepository.countByStatus(StatusMaquina.EM_MANUTENCAO);
    }


    @Transactional(readOnly = true)
    @Override
    public long countOperando() {
        return maquinaRepository.countByStatus(StatusMaquina.OPERANDO);
    }


    @Transactional(readOnly = true)
    @Override
    public long countParadas() {
        return maquinaRepository.countByStatus(StatusMaquina.PARADA);
    }


    @Transactional(readOnly = true)
    @Override
    public Optional<MaquinaResponse> findPublicById(Long id) {
        return maquinaRepository.findById(id).map(maquinaMapper::toResponse);
    }


    @Transactional(readOnly = true)
    @Override
    public boolean existsById(Long id) {
        return maquinaRepository.existsById(id);
    }


    @Transactional
    @Override
    public void atualizarStatus(Long id, StatusMaquina status) {
        if (status == null) {
            throw new InvalidDataException("Status da máquina é obrigatório");
        }

        Maquina maquina = maquinaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Máquina não encontrada"));

        if (status == STATUS_MAQUINA.EM_MANUTENCAO
                && maquina.getStatus() != STATUS_MAQUINA.EM_MANUTENCAO) {
            maquina.setUltimaManutencaoEm(LocalDateTime.now());
        }

        maquina.setStatus(status);
        maquinaRepository.save(maquina);
    }
}
