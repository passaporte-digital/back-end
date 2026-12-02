package br.com.passaportedigital.maquina.interno.entity;


import br.com.passaportedigital.maquina.publico.enums.StatusMaquina;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entidade que representa uma máquina registrada no sistema.
 * Cada máquina possui identificador único, código, nome, descrição,
 * status de operação e URL de foto.
 */
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "maquinas")
@Builder
public class Maquina {

    /**
     * Identificador único da máquina.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Código único da máquina (ex: MAQ-001).
     * Obrigatório e irrepetível.
     */
    @Column(nullable = false, unique = true, length = 50)
    private String codigo;

    /**
     * Nome da máquina.
     * Obrigatório, até 100 caracteres.
     */
    @Column(nullable = false, length = 100)
    private String nome;

    /**
     * Descrição detalhada da máquina.
     * Opcional, até 500 caracteres.
     */
    @Column(length = 500)
    private String descricao;

    /**
     * Status atual da máquina.
     * Obrigatório, até 30 caracteres.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusMaquina status;

    /**
     * URL da foto da máquina.
     * Opcional, até 500 caracteres.
     */
    @Column(name = "url_foto", length = 500)
    private String urlFoto;

    @Column(name = "ultima_manutencao_em")
    private LocalDateTime ultimaManutencaoEm;

}
