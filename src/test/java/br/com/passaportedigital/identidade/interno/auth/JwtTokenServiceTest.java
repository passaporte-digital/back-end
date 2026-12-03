package br.com.passaportedigital.identidade.interno.auth;

import br.com.passaportedigital.identidade.publico.dto.response.TokenResponse;
import br.com.passaportedigital.identidade.interno.security.JwtProperties;
import br.com.passaportedigital.identidade.interno.usuario.Perfil;
import br.com.passaportedigital.identidade.interno.usuario.UserAccount;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenServiceTest {

    @Test
    void issueGeraTokenAssinadoComClaimsDeUsuarioERole() {
        String segredo = "01234567890123456789012345678901-segredo-teste";
        SecretKeySpec chave = new SecretKeySpec(segredo.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        JwtProperties properties = new JwtProperties(segredo, Duration.ofMinutes(30), "passaporte-digital-test");
        JwtTokenService tokenService = new JwtTokenService(
                new NimbusJwtEncoder(new ImmutableSecret<>(chave)),
                properties
        );
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(chave)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        UserAccount usuario = new UserAccount("Prof. Maria", "maria@exemplo.com", "hash", new Perfil(1L, "PROFESSOR"));
        usuario.setId(42L);

        TokenResponse resposta = tokenService.issue(usuario);
        Jwt jwt = decoder.decode(resposta.accessToken());

        assertThat(resposta.tokenType()).isEqualTo("Bearer");
        assertThat(resposta.expiresIn()).isEqualTo(1800L);
        assertThat(jwt.getSubject()).isEqualTo("42");
        assertThat(jwt.getClaimAsString("iss")).isEqualTo("passaporte-digital-test");
        assertThat(jwt.getClaimAsString("email")).isEqualTo("maria@exemplo.com");
        assertThat(jwt.getClaimAsStringList("roles")).containsExactly("PROFESSOR");
    }
}
