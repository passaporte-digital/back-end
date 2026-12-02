package br.com.passaportedigital.maquina.interno.mapper;

import br.com.passaportedigital.maquina.interno.entity.Maquina;
import br.com.passaportedigital.maquina.publico.enums.StatusMaquina;
import br.com.passaportedigital.maquina.publico.dto.request.MaquinaRequest;
import br.com.passaportedigital.maquina.publico.dto.response.MaquinaResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper responsável pela conversão entre entidades, DTOs de request e response
 * relacionados a máquinas.
 */
@Component
public class MaquinaMapper {

    /**
     * Converte um DTO de request em uma entidade Maquina.
     *
     * @param request dados de entrada da máquina
     * @param codigo código gerado para a máquina
     * @return entidade Maquina pronta para persistência
     */
    public Maquina toEntity(MaquinaRequest request, String codigo) {

        return Maquina.builder()
                .codigo(codigo)
                .nome(request.nome())
                .descricao(request.descricao())
                .urlFoto(request.urlFoto())
                .status(StatusMaquina.OPERANDO)
                .build();
    }

    /**
     * Converte uma entidade Maquina em um DTO de response.
     *
     * @param maquina entidade a ser convertida
     * @return dados da máquina formatados para response
     */
    public MaquinaResponse toResponse(Maquina maquina) {

        return new MaquinaResponse(
                maquina.getId(),
                maquina.getCodigo(),
                maquina.getNome(),
                maquina.getDescricao(),
                maquina.getStatus(),
                maquina.getUrlFoto(),
                maquina.getUltimaManutencaoEm()
        );
    }

    /**
     * Atualiza os dados de uma entidade Maquina existente com base no DTO de request.
     *
     * @param request dados de entrada com as atualizações
     * @param maquina entidade que será atualizada
     */
    public void updateEntity(MaquinaRequest request, Maquina maquina) {
        maquina.setNome(request.nome());
        maquina.setDescricao(request.descricao());
        maquina.setUrlFoto(request.urlFoto());
    }
}