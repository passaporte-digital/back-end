package br.com.passaportedigital.maquina.interno.repository;

import br.com.passaportedigital.maquina.interno.entity.Maquina;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MaquinaRepository extends JpaRepository<Maquina , Long> {

    boolean existsByIdentificador(String identificador);
}
