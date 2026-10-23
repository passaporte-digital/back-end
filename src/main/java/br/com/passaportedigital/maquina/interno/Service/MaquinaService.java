
package br.com.passaportedigital.maquina.interno.Service;

import br.com.passaportedigital.maquina.interno.Mapper.MaquinaMapper;
import br.com.passaportedigital.maquina.interno.entity.Maquina;
import br.com.passaportedigital.maquina.interno.exception.IdentificadorDuplicadoException;
import br.com.passaportedigital.maquina.interno.repository.MaquinaRepository;
import br.com.passaportedigital.maquina.publico.dto.request.MaquinaRequest;
import br.com.passaportedigital.maquina.publico.dto.response.MaquinaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Serviço responsável pelas operações de negócio relacionadas às máquinas.
 * Gerencia o cadastro, a consulta e a atualização dos dados,
 * utilizando o repository para persistência e o mapper para conversão dos DTOs.
 */
@RequiredArgsConstructor
@Service
public class MaquinaService {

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

        return maquinaMapper.toResponse(maquina);
    }
}
