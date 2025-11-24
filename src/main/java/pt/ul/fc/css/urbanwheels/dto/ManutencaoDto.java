package pt.ul.fc.css.urbanwheels.dto;

import java.time.LocalDateTime;

public class ManutencaoDto {

    private Long id;
    private LocalDateTime dataInicio;
    private LocalDateTime dataFim;
    private String descricao;
    private double custo;
    private Long bicicletaId;

    public ManutencaoDto() {}

    public ManutencaoDto(Long id, LocalDateTime dataInicio, LocalDateTime dataFim, String descricao, double custo, Long bicicletaId) {
        this.id = id;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.descricao = descricao;
        this.custo = custo;
        this.bicicletaId = bicicletaId;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDateTime dataInicio) { this.dataInicio = dataInicio; }

    public LocalDateTime getDataFim() { return dataFim; }
    public void setDataFim(LocalDateTime dataFim) { this.dataFim = dataFim; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public double getCusto() { return custo; }
    public void setCusto(double custo) { this.custo = custo; }

    public Long getBicicletaId() { return bicicletaId; }
    public void setBicicletaId(Long bicicletaId) { this.bicicletaId = bicicletaId; }
}
