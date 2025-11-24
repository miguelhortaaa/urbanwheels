package pt.ul.fc.css.urbanwheels.entities;

import jakarta.persistence.*;

/**
 * Entidade abstrata que representa um Utilizador.
 * Pode ser Cliente ou Admin.
 */
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Utilizador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    // Construtor vazio necessário para o JPA
    public Utilizador() {}

    public Utilizador(String nome, String email) {
        this.nome = nome;
        this.email = email;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
