package br.com.passaportedigital.atendimento.interno.entity;

import br.com.passaportedigital.atendimento.publico.STATUS_ATENDIMENTO;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Representa o registro de um atendimento realizado para uma solicitaÃ§Ã£o.
 *
 * Os IDs de solicitaÃ§Ã£o e professor sÃ£o armazenados como nÃºmeros, sem importar
 * as entidades internas de outros mÃ³dulos. A existÃªncia dos relacionamentos Ã©
 * protegida pelas chaves estrangeiras jÃ¡ definidas no banco de dados.
 */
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

    @Column(name = "solicitacao_id", nullable = false)
    private Long solicitacaoId;

    @Column(name = "professor_id", nullable = false)
    private Long professorId;

    @Column(name = "data_inicio", nullable = false)
    private LocalDateTime dataInicio;

    @Column(name = "data_fim")
    private LocalDateTime dataFim;

    @Column(name = "nome_responsavel", nullable = false, length = 50)
    private String nomeResponsavel;

    @Column(nullable = false, length = 20)
    private String prioridade;

    @Column(name = "categoria_tecnica", nullable = false, length = 50)
    private String categoriaTecnica;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private STATUS_ATENDIMENTO status;

    @Column(name = "parecer_tecnico", nullable = false, length = 600)
    private String parecerTecnico;

    @Column(name = "acoes_preventivas", nullable = false, length = 200)
    private String acoesPreventivas;

    @Column(name = "acoes_corretivas", nullable = false, length = 200)
    private String acoesCorretivas;

    @Column(name = "status_maquina", nullable = false, length = 30)
    private String statusMaquina;
}
