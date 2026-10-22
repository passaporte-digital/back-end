package br.com.passaportedigital.maquina.interno.Mapper;

import br.com.passaportedigital.maquina.interno.entity.Maquina;
import br.com.passaportedigital.maquina.publico.dto.request.MaquinaRequest;
import br.com.passaportedigital.maquina.publico.dto.response.MaquinaResponse;
import org.springframework.stereotype.Component;

@Component
public class MaquinaMapper {

    public Maquina toEntity(MaquinaRequest request) {

        return Maquina.builder()
                .nome(request.nome())
                .descricao(request.descricao())
                .urlFoto(request.urlFoto())
                .status("DISPONIVEL")
                .build();
    }

    public MaquinaResponse toResponse(Maquina maquina) {

        return new MaquinaResponse(
                maquina.getId(),
                maquina.getCodigo(),
                maquina.getNome(),
                maquina.getDescricao(),
                maquina.getStatus(),
                maquina.getUrlFoto()
        );
    }

    public void EntityUpdate(MaquinaRequest request , Maquina maquina) {
        maquina.setNome(request.nome());
        maquina.setDescricao(request.descricao());
        maquina.setUrlFoto(request.urlFoto());
    }
}
