package pt.ul.fc.css.urbanwheels.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;


/**
 * Entidade que representa uma Bicicleta.
 * Cada bicicleta tem
 * id
 * modelo
 * estado
 * estacaoAtual Estacao
 * viagens List<Viagem>
 * manutencoes List<Manutencao>
 */
@Entity
public class Bicicleta {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String modelo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoBicicleta estado;

    @ManyToOne
    @JoinColumn(name = "estacao_atual_id") // FK
    private Estacao estacaoAtual;

    // Construtor vazio necessário para o JPA.
    public Bicicleta() {}
    
    // construtor principal para criar bicicletas
    public Bicicleta(String modelo, EstadoBicicleta estado, Estacao estacaoAtual) {
        this.modelo = modelo;
        this.estado = estado;
        this.estacaoAtual = estacaoAtual;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public EstadoBicicleta getEstado() { return estado; }
    public void setEstado(EstadoBicicleta estado) { this.estado = estado; }

    public Estacao getEstacaoAtual() { return estacaoAtual; }
    public void setEstacaoAtual(Estacao estacaoAtual) { this.estacaoAtual = estacaoAtual; }
}
