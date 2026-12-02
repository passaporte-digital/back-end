package br.com.passaportedigital.identidade.interno.usuario;

import br.com.passaportedigital.identidade.publico.enums.Role;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;

@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "senha_hash", nullable = false, length = 255)
    private String passwordHash;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "perfil_id", nullable = false)
    private Perfil perfil;

    @Column(name = "url_foto", length = 500)
    private String urlFoto;

    @Column(name = "criado_em")
    private LocalDate criadoEm;

    public Role getRole() {
        if (this.perfil == null || this.perfil.getId() == null) {
            return null;
        }
        return Role.fromId(this.perfil.getId());
    }

    public void setRole(Role role) {
        if (role == null) {
            this.perfil = null;
        } else {
            this.perfil = new Perfil(role.getId(), role.name());
        }
    }

    @PrePersist
    public void prePersist() {
        if (this.criadoEm == null) {
            this.criadoEm = LocalDate.now();
        }
    }

    public UserAccount(String nome, String email, String passwordHash, Perfil perfil) {
        this.nome = nome;
        this.email = email;
        this.passwordHash = passwordHash;
        this.perfil = perfil;
    }

}
