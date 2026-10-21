package br.com.passaportedigital.identidade.publico;

import java.util.Optional;

public interface IdentityContract {

    /**
     * Busca dados públicos do usuário para uso em outros módulos.
     */
    Optional<UserDto> findById(Long userId);

    /**
     * Verifica se determinado e-mail já está em uso.
     */
    boolean existsByEmail(String email);
}
