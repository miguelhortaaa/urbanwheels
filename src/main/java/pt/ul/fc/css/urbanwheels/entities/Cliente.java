package pt.ul.fc.css.urbanwheels.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import pt.ul.fc.css.urbanwheels.enums.TipoSubscricao;

/**
 * Entidade que representa um Cliente.
 * Clientes podem fazer viagens.
 */
@Entity
public class Cliente extends Utilizador {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoSubscricao subscricao;

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Viagem> viagens = new ArrayList<>();

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Reserva> reservas = new ArrayList<>();

    // Construtor vazio necessário para o JPA
    public Cliente() {}

    public Cliente(String nome, String email, TipoSubscricao subscricao) {
        super(nome, email);
        this.subscricao = subscricao;
    }

    // Getters e Setters
    public TipoSubscricao getSubscricao() { return subscricao; }
    public void setSubscricao(TipoSubscricao subscricao) { this.subscricao = subscricao; }

    public List<Viagem> getViagens() { return viagens; }
    public void setViagens(List<Viagem> viagens) { this.viagens = viagens; }

    public List<Reserva> getReservas() { return reservas; }
    public void setReservas(List<Reserva> reservas) { this.reservas = reservas; }
}
