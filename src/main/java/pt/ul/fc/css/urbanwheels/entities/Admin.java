package pt.ul.fc.css.urbanwheels.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

/**
 * Entidade que representa um Administrador.
 * Administradores podem gerir manutenções, estações e bicicletas.
 */
@Entity
public class Admin extends Utilizador {

    @OneToMany(mappedBy = "admin", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Manutencao> manutencoes = new ArrayList<>();

    // Construtor vazio necessário para o JPA
    public Admin() {}

    public Admin(String nome, String email) {
        super(nome, email);
    }

    // Getters e Setters
    public List<Manutencao> getManutencoes() { return manutencoes; }
    public void setManutencoes(List<Manutencao> manutencoes) { this.manutencoes = manutencoes; }
}
