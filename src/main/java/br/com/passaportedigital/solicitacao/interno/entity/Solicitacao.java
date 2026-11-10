package br.com.passaportedigital.solicitacao.interno.entity;

import br.com.passaportedigital.solicitacao.publico.CATEGORIA_TECNICA;
import br.com.passaportedigital.solicitacao.publico.PRIORIDADE;
import br.com.passaportedigital.solicitacao.publico.STATUS_SOLICITACAO;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "solicitacoes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Solicitacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String numero;

    @Column(name = "solicitante_id", nullable = false)
    private Long solicitanteId;

    @Column(name = "maquina_id", nullable = false)
    private Long maquinaId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private CATEGORIA_TECNICA tipo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PRIORIDADE prioridade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private STATUS_SOLICITACAO status;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    public void prePersist() {
        if (this.criadoEm == null) {
            this.criadoEm = LocalDateTime.now();
        }
        if (this.status == null) {
            this.status = STATUS_SOLICITACAO.EM_ANALISE;
        }
    }
}
