
package br.com.passaportedigital.identidade.interno.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;

// Imports de CORS
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

// Encoders de Senha
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter
    ) throws Exception {

        http
                // Desabilita CSRF para a API REST
                .csrf(AbstractHttpConfigurer::disable)

                // Habilita a configuração de CORS
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // Não cria sessões no servidor
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Define as permissões dos endpoints
                .authorizeHttpRequests(auth -> auth
                        // Permite acesso aos endpoints de autenticação
                        .requestMatchers("/auth/**").permitAll()

                        // Permite acesso à documentação Swagger
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        // Exige autenticação para os demais endpoints
                        .anyRequest().authenticated()
                )

                // Configura a validação do JWT nas requisições
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter))
                );

        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        // Permite requisições dos front-ends Next.js
        configuration.setAllowedOriginPatterns(List.of(
                "http://localhost:3000",
                "http://localhost:3001"
        ));

        // Define os métodos HTTP permitidos
        configuration.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "PATCH",
                "DELETE",
                "OPTIONS"
        ));

        // Permite todos os cabeçalhos das requisições
        configuration.setAllowedHeaders(List.of("*"));

        // Permite requisições com credenciais
        configuration.setAllowCredentials(true);

        // Cria a configuração de CORS
        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        // Aplica o CORS a todos os endpoints
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
PasswordEncoder passwordEncoder() {
    // BCrypt puro: hashes no banco não precisam de prefixo {bcrypt}.
    return new BCryptPasswordEncoder();
}

    @Bean
    AuthenticationManager authenticationManager(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder
    ) {

        // Utiliza o UserDetailsService para buscar o usuário
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        // Configura a verificação das senhas
        provider.setPasswordEncoder(passwordEncoder);

        // Gerencia o processo de autenticação
        return new ProviderManager(provider);
    }

    @Bean
    JwtEncoder jwtEncoder(JwtProperties properties) {

        // Responsável por assinar os tokens JWT
        return new NimbusJwtEncoder(
                new ImmutableSecret<>(secretKey(properties))
        );
    }

    @Bean
    JwtDecoder jwtDecoder(JwtProperties properties) {

        // Responsável por validar a assinatura dos tokens
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(secretKey(properties))
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        // Valida as informações padrão e o emissor do token
        decoder.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(properties.issuer())
        );

        return decoder;
    }

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {

        // Lê as permissões armazenadas na claim "roles"
        JwtGrantedAuthoritiesConverter authorities =
                new JwtGrantedAuthoritiesConverter();

        authorities.setAuthoritiesClaimName("roles");

        // Adiciona o prefixo ROLE_ às permissões
        authorities.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(authorities);

        return converter;
    }

    private static SecretKey secretKey(JwtProperties properties) {

        // Converte a chave secreta em uma SecretKey
        // utilizada pelo algoritmo HMAC SHA-256
        return new SecretKeySpec(
                properties.secret().getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
        );
    }
}
