package br.com.passaportedigital.maquina.interno.Service;

import br.com.passaportedigital.maquina.interno.repository.MaquinaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class UsuarioService {

    private final MaquinaRepository maquinaRepository;

    public MaquinaResponse save(MaquinaRequest request) {

    }
}
