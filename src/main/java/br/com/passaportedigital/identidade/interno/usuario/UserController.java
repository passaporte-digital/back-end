package br.com.passaportedigital.identidade.interno.usuario;

import br.com.passaportedigital.identidade.publico.IdentityContract;
import br.com.passaportedigital.identidade.publico.dto.response.UserDto;
import br.com.passaportedigital.shared.config.SwaggerConfig;
import br.com.passaportedigital.shared.exception.NotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Usuários")
public class UserController {

    private final IdentityContract identityContract;

    @GetMapping("/me")
    @Operation(summary = "Dados do usuário autenticado")
    @SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
    public UserDto me(@AuthenticationPrincipal Jwt jwt) {
        return identityContract.findById(Long.parseLong(jwt.getSubject()))
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));
    }
}
