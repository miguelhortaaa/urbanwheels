package pt.ul.fc.css.urbanwheels.weatherwise.dto;

import java.time.LocalDate;

public class PrevisaoDto {
    private String condicao;
    private Double temperatura;
    private LocalDate data;
    private String localidade;

    public PrevisaoDto() {}

    public PrevisaoDto(String condicao, Double temperatura, LocalDate data, String localidade) {
        this.condicao = condicao;
        this.temperatura = temperatura;
        this.data = data;
        this.localidade = localidade;
    }

    // Getters e Setters
    public String getCondicao() { return condicao; }
    public void setCondicao(String condicao) { this.condicao = condicao; }

    public Double getTemperatura() { return temperatura; }
    public void setTemperatura(Double temperatura) { this.temperatura = temperatura; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public String getLocalidade() { return localidade; }
    public void setLocalidade(String localidade) { this.localidade = localidade; }
}

