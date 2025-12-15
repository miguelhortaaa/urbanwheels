package pt.ul.fc.css.urbanwheels.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;


/**
 * Entidade que representa uma Estação.
 * Cada estação tem nome, localização com latitude/longitude e capacidade máxima.
 */


@Entity
public class Estacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nome;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @Column(nullable = false)
    private int capacidadeMaxima;

    // IMPORTANTE: Sem orphanRemoval para não apagar bicicletas quando desassociadas
    @OneToMany(mappedBy = "estacaoAssociada")
    private List<Bicicleta> bicicletas = new ArrayList<>();

    //  Construtor vazio necessário para o JPA.
    public Estacao() {}

    // construtor principal para criar estações
    public Estacao(String nome, double latitude, double longitude, int capacidadeMaxima, List<Bicicleta> bicicletas) {
        this.nome = nome;
        this.latitude = latitude;
        this.longitude = longitude;
        this.capacidadeMaxima = capacidadeMaxima;
        this.bicicletas = bicicletas != null ? bicicletas : new ArrayList<>();
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public int getCapacidadeMaxima() { return capacidadeMaxima; }
    public void setCapacidadeMaxima(int capacidadeMaxima) { this.capacidadeMaxima = capacidadeMaxima; }

    public List<Bicicleta> getBicicletas() { return bicicletas; }
    public void setBicicletas(List<Bicicleta> bicicletas) { this.bicicletas = bicicletas; }

    // Outros métodos
    public void addBicicleta(Bicicleta b) {
        if (!bicicletas.contains(b)) {
            bicicletas.add(b);
            b.setEstacaoAssociada(this);
        }
    }

    public void removeBicicleta(Bicicleta b) {
        bicicletas.remove(b);
        b.setEstacaoAssociada(null);
    }
}
