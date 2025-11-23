package pt.ul.fc.css.urbanwheels.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entidade que representa uma Viagem.
 * Uma viagem é feita por um cliente, com uma bicicleta,
 * desde uma estação de origem até uma estação de destino.
 */
@Entity
public class Viagem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime inicioViagem;

    @Column
    private LocalDateTime fimViagem;

    @ManyToOne
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "bicicleta_id", nullable = false)
    private Bicicleta bicicleta;

    @ManyToOne
    @JoinColumn(name = "estacao_origem_id", nullable = false)
    private Estacao estacaoOrigem;

    @ManyToOne
    @JoinColumn(name = "estacao_destino_id")
    private Estacao estacaoDestino;

    // Construtor vazio necessário para o JPA
    public Viagem() {}

    public Viagem(LocalDateTime inicioViagem, Cliente cliente, Bicicleta bicicleta, Estacao estacaoOrigem) {
        this.inicioViagem = inicioViagem;
        this.cliente = cliente;
        this.bicicleta = bicicleta;
        this.estacaoOrigem = estacaoOrigem;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getInicioViagem() { return inicioViagem; }
    public void setInicioViagem(LocalDateTime inicioViagem) { this.inicioViagem = inicioViagem; }

    public LocalDateTime getFimViagem() { return fimViagem; }
    public void setFimViagem(LocalDateTime fimViagem) { this.fimViagem = fimViagem; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public Bicicleta getBicicleta() { return bicicleta; }
    public void setBicicleta(Bicicleta bicicleta) { this.bicicleta = bicicleta; }

    public Estacao getEstacaoOrigem() { return estacaoOrigem; }
    public void setEstacaoOrigem(Estacao estacaoOrigem) { this.estacaoOrigem = estacaoOrigem; }

    public Estacao getEstacaoDestino() { return estacaoDestino; }
    public void setEstacaoDestino(Estacao estacaoDestino) { this.estacaoDestino = estacaoDestino; }

    // Methods
    public boolean isEmCurso() {
        return fimViagem == null;
    }
}
