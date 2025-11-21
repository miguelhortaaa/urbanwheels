package pt.ul.fc.css.urbanwheels.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;


/**
 * Entidade que representa uma Bicicleta.
 * Cada bicicleta tem
 * id
 * modelo
 * estado
 * estacaoAssociada Estacao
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
    @JoinColumn(name = "estacao_associada_id") // FK
    private Estacao estacaoAssociada;

    @OneToMany(mappedBy = "bicicleta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Manutencao> manutencoes = new ArrayList<>();

    // Construtor vazio necessário para o JPA.
    public Bicicleta() {}
    
    // construtor principal para criar bicicletas
    public Bicicleta(String modelo, EstadoBicicleta estado, Estacao estacaoAssociada, List<Manutencao> manutencoes) {
        this.modelo = modelo;
        this.estado = estado;
        this.estacaoAssociada = estacaoAssociada;
        this.manutencoes = manutencoes;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public EstadoBicicleta getEstado() { return estado; }
    public void setEstado(EstadoBicicleta estado) { this.estado = estado; }

    public Estacao getEstacaoAssociada() { return estacaoAssociada; }
    public void setEstacaoAssociada(Estacao estacaoAssociada) { this.estacaoAssociada = estacaoAssociada; }

    public List<Manutencao> getManutencoes() { return manutencoes; }
    public void setManutencoes(List<Manutencao> manutencoes) { this.manutencoes = manutencoes; }
}
