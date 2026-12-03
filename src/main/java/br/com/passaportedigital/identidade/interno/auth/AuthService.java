package br.com.passaportedigital.identidade.interno.auth;

import br.com.passaportedigital.identidade.publico.dto.request.LoginRequest;
import br.com.passaportedigital.identidade.publico.dto.request.RegistroRequest;
import br.com.passaportedigital.identidade.publico.dto.response.TokenResponse;
import br.com.passaportedigital.identidade.interno.usuario.Perfil;
import br.com.passaportedigital.identidade.interno.usuario.PerfilRepository;
import br.com.passaportedigital.identidade.interno.usuario.UserAccount;
import br.com.passaportedigital.identidade.interno.usuario.UserRepository;
import br.com.passaportedigital.identidade.publico.enums.Role;
import br.com.passaportedigital.identidade.publico.dto.response.UserDto;
import br.com.passaportedigital.shared.exception.ConflictException;
import br.com.passaportedigital.shared.exception.NotFoundException;
import br.com.passaportedigital.shared.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String INVALID_CREDENTIALS = "Credenciais inválidas";
    private static final Long PERFIL_ALUNO_PADRAO = Role.ALUNO.getId();

    private final AuthenticationManager authenticationManager;
    private final UserRepository users;
    private final PerfilRepository perfis;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService tokens;

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        try {
            authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(email, request.password()));
        } catch (AuthenticationException ex) {
            // Mesma mensagem para usuario inexistente, senha errada ou conta desativada: nao revela qual foi.
            throw new UnauthorizedException(INVALID_CREDENTIALS);
        }

        UserAccount user = users.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException(INVALID_CREDENTIALS));
        return tokens.issue(user);
    }

    @Transactional
    public UserDto registro(RegistroRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (users.existsByEmail(email)) {
            throw new ConflictException("E-mail ja esta em uso");
        }

        Perfil perfil = perfis.findById(PERFIL_ALUNO_PADRAO)
                .orElseThrow(() -> new NotFoundException("Perfil nao encontrado"));

        UserAccount user = new UserAccount(
                request.nome().trim(),
                email,
                passwordEncoder.encode(request.password()),
                perfil
        );

        UserAccount saved = users.save(user);
        return toDto(saved);
    }

    private static UserDto toDto(UserAccount user) {
        return new UserDto(
                user.getId(),
                user.getEmail(),
                user.getNome(),
                user.getRole(),
                user.getCriadoEm(),
                user.getUrlFoto()
        );
    }
}
