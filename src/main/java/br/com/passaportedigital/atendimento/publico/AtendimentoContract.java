package br.com.passaportedigital.atendimento.publico;

import br.com.passaportedigital.atendimento.publico.dto.response.CategoriaDto;

import java.util.List;

/**
 * Contrato público do módulo de Atendimento para consumo por outros módulos (como o Dashboard).
 */
public interface AtendimentoContract {

    /**
     * Retorna a quantidade de atendimentos agrupados por categoria técnica.
     */
    List<CategoriaDto> contarPorCategoria();
}
