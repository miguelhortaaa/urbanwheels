package pt.ul.fc.css.urbanwheels.dto;

import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;; 
/**
 * Data Transfer Object para a entidade Bicicleta.
 * Utilizado para as operações de leitura/escrita via API, para nao expor diretamente a entidade JPA.
 */
public class BicicletaDto {
    
    private Long id;
    private String modelo;
    private EstadoBicicleta estado;
    private EstacaoDto estacaoAtual;

    // Construtor vazio necessário para frameworks de serialização/deserialização.
    public BicicletaDto() { }

    // Construtor de bicicleta dto para envio/receção de dados via API
    public BicicletaDto(Long id, String modelo, EstadoBicicleta estado, EstacaoDto estacaoAtual) {
        this.id = id;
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

    public EstacaoDto getEstacaoAtual() { return estacaoAtual; }
    public void setEstacaoAtual(EstacaoDto estacaoAtual) { this.estacaoAtual = estacaoAtual; }
}
