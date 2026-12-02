package br.com.passaportedigital.atendimento.interno.entity;

import br.com.passaportedigital.atendimento.publico.enums.StatusAtendimento;
import br.com.passaportedigital.maquina.publico.enums.StatusMaquina;
import br.com.passaportedigital.solicitacao.publico.enums.CategoriaTecnica;
import br.com.passaportedigital.solicitacao.publico.enums.Prioridade;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "atendimento")
@Getter
@Setter
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
public class Atendimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "solicitacao_id", nullable = false, unique = true)
    private Long solicitacaoId;

    @Column(name = "professor_id", nullable = false)
    private Long professorId;

    @Column(name = "data_inicio", nullable = false)
    private LocalDateTime dataInicio;

    @Column(name = "data_fim")
    private LocalDateTime dataFim;

    @Column(name = "nome_responsavel", nullable = false, length = 50)
    private String nomeResponsavel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Prioridade prioridade;

    @Enumerated(EnumType.STRING)
    @Column(name = "categoria_tecnica", nullable = false, length = 50)
    private CategoriaTecnica categoriaTecnica;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private StatusAtendimento status;

    @Column(name = "parecer_tecnico", nullable = false, length = 600)
    private String parecerTecnico;

    @Column(name = "acoes_preventivas", nullable = false, length = 200)
    private String acoesPreventivas;

    @Column(name = "acoes_corretivas", nullable = false, length = 200)
    private String acoesCorretivas;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_maquina", nullable = false, length = 30)
    private StatusMaquina statusMaquina;
}
