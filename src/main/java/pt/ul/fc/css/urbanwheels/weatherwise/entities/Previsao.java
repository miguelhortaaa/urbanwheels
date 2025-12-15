package pt.ul.fc.css.urbanwheels.weatherwise.entities;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "previsao", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"localidade_id", "data_dia"})
})
public class Previsao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "data_dia", nullable = false)
    private LocalDate dataDia;

    @Column(name = "condicao", nullable = false, length = 20)
    private String condicao;

    @Column(name = "temperatura", nullable = false)
    private Double temperatura;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "localidade_id", nullable = false)
    private Localidade localidade;

    public Previsao() {}

    public Previsao(LocalDate dataDia, String condicao, Double temperatura, Localidade localidade) {
        this.dataDia = dataDia;
        this.condicao = condicao;
        this.temperatura = temperatura;
        this.localidade = localidade;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getDataDia() { return dataDia; }
    public void setDataDia(LocalDate dataDia) { this.dataDia = dataDia; }

    public String getCondicao() { return condicao; }
    public void setCondicao(String condicao) { this.condicao = condicao; }

    public Double getTemperatura() { return temperatura; }
    public void setTemperatura(Double temperatura) { this.temperatura = temperatura; }

    public Localidade getLocalidade() { return localidade; }
    public void setLocalidade(Localidade localidade) { this.localidade = localidade; }
}

