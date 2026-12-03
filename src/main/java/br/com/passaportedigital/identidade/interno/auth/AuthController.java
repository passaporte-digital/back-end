package br.com.passaportedigital.identidade.interno.auth;

import br.com.passaportedigital.identidade.publico.dto.request.LoginRequest;
import br.com.passaportedigital.identidade.publico.dto.request.RegistroRequest;
import br.com.passaportedigital.identidade.publico.dto.response.TokenResponse;
import br.com.passaportedigital.identidade.publico.dto.response.UserDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Autentica com e-mail e senha e devolve um JWT")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/registro")
    @Operation(summary = "Cadastra um novo usuario com perfil ALUNO")
    public UserDto registro(@Valid @RequestBody RegistroRequest request) {
        return authService.registro(request);
    }
}
