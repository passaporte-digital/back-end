package br.com.passaportedigital.maquina.interno.controller;

import br.com.passaportedigital.maquina.interno.Service.MaquinaService;
import br.com.passaportedigital.maquina.publico.dto.request.MaquinaRequest;
import br.com.passaportedigital.maquina.publico.dto.response.MaquinaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/maquinas")
@RequiredArgsConstructor
public class MaquinaController {

    private final MaquinaService maquinaService;

    @PostMapping
    public ResponseEntity<MaquinaResponse> save(
            @RequestBody MaquinaRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(maquinaService.save(request));
    }

    @GetMapping
    public ResponseEntity<List<MaquinaResponse>> findAll() {

        return ResponseEntity.ok(maquinaService.findALl());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MaquinaResponse> findById(
            @PathVariable Long id) {

        return ResponseEntity.ok(maquinaService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MaquinaResponse> update(
            @PathVariable Long id,
            @RequestBody MaquinaRequest request) {

        return ResponseEntity.ok(maquinaService.update(request, id));
    }

}
