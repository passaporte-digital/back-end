package br.com.passaportedigital.maquina.publico;

import br.com.passaportedigital.maquina.publico.dto.response.MaquinaResponse;
import br.com.passaportedigital.maquina.publico.enums.StatusMaquina;

import java.util.Optional;

/**
 * Contrato público do módulo de Máquinas para consumo por outros módulos.
 */
public interface MaquinaContract {

    /**
     * Quantidade de máquinas em manutenção.
     */
    long countEmManutencao();

    /**
     * Quantidade de máquinas operando.
     */
    long countOperando();

    /**
     * Quantidade de máquinas paradas.
     */
    long countParadas();

    /**
     * Busca dados públicos da máquina por ID.
     */
    Optional<MaquinaResponse> findPublicById(Long id);

    /**
     * Verifica se uma máquina existe pelo ID.
     */
    boolean existsById(Long id);

    /**
     * Atualiza o status da máquina pelo ID.
     */
    void atualizarStatus(Long id, StatusMaquina status);
}
