package br.com.passaportedigital.solicitacao.interno.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Foto/arquivo anexado a uma solicitação. Uma solicitação pode ter vários anexos.
 * O banco guarda só a URL; a imagem em si fica no Cloudinary.
 */
@Entity
@Table(name = "anexos_solicitacao")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnexoSolicitacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "solicitacao_id", nullable = false)
    private Long solicitacaoId;

    @Column(name = "url_arquivo", nullable = false, length = 500)
    private String urlArquivo;

    @Column(name = "tamanho_bytes")
    private Long tamanhoBytes;
}
