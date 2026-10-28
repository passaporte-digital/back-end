package br.com.passaportedigital.maquina.interno.repository;

import br.com.passaportedigital.maquina.interno.entity.Maquina;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repository para operações de persistência da entidade Maquina.
 * Fornece métodos de consulta e gerenciamento de máquinas no banco de dados.
 */
@Repository
public interface MaquinaRepository extends JpaRepository<Maquina , Long> {

    /**
     * Verifica se já existe uma máquina com o código informado.
     *
     * @param codigo código da máquina a ser verificado
     * @return true se o código estiver em uso, false caso contrário
     */
    boolean existsByCodigo(String codigo);

    /**
     * Gera o próximo valor da sequência de códigos das máquinas.
     *
     * @return próximo número da sequência
     */
    @Query(
            value = "SELECT nextval('maquina_codigo_seq')",
            nativeQuery = true
    )
    Long gerarProximoCodigo();

    @Query(
            value = "SELECT COUNT(*) FROM maquinas WHERE status = 'EM_MANUTENCAO'",
            nativeQuery =
                    true
    )
    long countEmManutencao();
    @Query(
            value = "SELECT COUNT(*) FROM maquinas WHERE status = 'OPERANDO'",
            nativeQuery =
                    true
    )
    long countOperando();
}
