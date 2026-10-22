package br.com.passaportedigital.maquina.interno.Service;

import br.com.passaportedigital.maquina.interno.Mapper.MaquinaMapper;
import br.com.passaportedigital.maquina.interno.entity.Maquina;
import br.com.passaportedigital.maquina.interno.repository.MaquinaRepository;
import br.com.passaportedigital.maquina.publico.dto.request.MaquinaRequest;
import br.com.passaportedigital.maquina.publico.dto.response.MaquinaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class MaquinaService {

    private final MaquinaRepository maquinaRepository;
    private final MaquinaMapper maquinaMapper;

    public MaquinaResponse save(MaquinaRequest request) {

        Maquina maquina = maquinaMapper.toEntity(request);

        Maquina maquinaSalvo = maquinaRepository.save(maquina);

        return maquinaMapper.toResponse(maquinaSalvo);
    }

    public List<MaquinaResponse> findALl() {

        return maquinaRepository.findAll().stream()
                .map(maquinaMapper :: toResponse)
                .toList();
    }

    public MaquinaResponse findById(Long id) {

        Maquina maquina = maquinaRepository.findById(id)
                .orElseThrow();

        return maquinaMapper.toResponse(maquina);
    }

    public MaquinaResponse update(MaquinaRequest request , Long id) {

        Maquina maquina = maquinaRepository.findById(id)
                .orElseThrow();

        maquinaMapper.EntityUpdate(request , maquina);

        Maquina maquinaSalvo = maquinaRepository.save(maquina);

        return maquinaMapper.toResponse(maquina);

    }
}
