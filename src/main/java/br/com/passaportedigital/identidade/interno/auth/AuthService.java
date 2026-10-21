package br.com.passaportedigital.identidade.interno.auth;

import br.com.passaportedigital.identidade.interno.usuario.UserRepository;
import br.com.passaportedigital.identidade.interno.usuario.UserAccount;
import br.com.passaportedigital.identidade.interno.usuario.UserRepository;
import br.com.passaportedigital.shared.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String INVALID_CREDENTIALS = "Credenciais inválidas";

    private final AuthenticationManager authenticationManager;
    private final UserRepository users;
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
}