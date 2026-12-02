package br.com.passaportedigital.identidade.interno.usuario;

import br.com.passaportedigital.identidade.publico.IdentityContract;
import br.com.passaportedigital.identidade.publico.dto.response.UserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IdentityService implements IdentityContract {

    private final UserRepository users;

    @Override
    @Transactional(readOnly = true)
    public Optional<UserDto> findById(Long userId) {
        return users.findById(userId).map(IdentityService::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return users.existsByEmail(normalize(email));
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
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
