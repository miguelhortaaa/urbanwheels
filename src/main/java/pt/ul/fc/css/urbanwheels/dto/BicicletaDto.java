package pt.ul.fc.css.urbanwheels.dto;

import java.util.List;

import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;;
/**
 * Data Transfer Object para a entidade Bicicleta.
 * Utilizado para as operações de leitura/escrita via API, para nao expor diretamente a entidade JPA.
 */
public class BicicletaDto {

    private Long id;
    private String modelo;
    private EstadoBicicleta estado;
    private Long estacaoAssociadaId;
    private List<Long> manutencoesId;

    // Construtor vazio necessário para frameworks de serialização/deserialização.
    public BicicletaDto() { }

    // Construtor de bicicleta dto para envio/receção de dados via API
    public BicicletaDto(
            Long id,
            String modelo,
            EstadoBicicleta estado,
            Long estacaoAssociadaId,
            List<Long> manutencoesId
        ) {
        this.id = id;
        this.modelo = modelo;
        this.estado = estado;
        this.estacaoAssociadaId = estacaoAssociadaId;
        this.manutencoesId = manutencoesId;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public EstadoBicicleta getEstado() { return estado; }
    public void setEstado(EstadoBicicleta estado) { this.estado = estado; }

    public Long getEstacaoAssociadaId() { return estacaoAssociadaId; }
    public void setEstacaoAssociadaId(Long estacaoAssociadaId) { this.estacaoAssociadaId = estacaoAssociadaId; }

    public List<Long> getManutencoesId() { return manutencoesId; }
    public void setManutencoesId(List<Long> manutencoesId) { this.manutencoesId = manutencoesId; }
}
