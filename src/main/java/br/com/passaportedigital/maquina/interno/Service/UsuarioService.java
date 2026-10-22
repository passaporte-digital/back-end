package br.com.passaportedigital.maquina.interno.Service;

import br.com.passaportedigital.maquina.interno.repository.MaquinaRepository;
import br.com.passaportedigital.maquina.publico.dto.request.MaquinaRequest;
import br.com.passaportedigital.maquina.publico.dto.response.MaquinaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class UsuarioService {

    private final MaquinaRepository maquinaRepository;

    public MaquinaResponse save(MaquinaRequest request) {

    }

    public List<MaquinaResponse> findALl() {

    }

    public MaquinaResponse findById(Long id) {

    }

    public MaquinaResponse update(MaquinaRequest request , Long id) {

    }
}
