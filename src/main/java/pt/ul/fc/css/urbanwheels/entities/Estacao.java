package pt.ul.fc.css.urbanwheels.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;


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
    
    //  Construtor vazio necessário para o JPA.
    public Estacao() {}

    // construtor principal para criar estações
    public Estacao(String nome, double latitude, double longitude, int capacidadeMaxima) {
        this.nome = nome;
        this.latitude = latitude;
        this.longitude = longitude;
        this.capacidadeMaxima = capacidadeMaxima;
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
}
