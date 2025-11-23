package pt.ul.fc.css.urbanwheels.dto;

import java.time.LocalDateTime;

/**
 * Data Transfer Object para a entidade Viagem.
 */
public class ViagemDto {

    private Long id;
    private LocalDateTime inicioViagem;
    private LocalDateTime fimViagem;
    private Long clienteId;
    private Long bicicletaId;
    private Long estacaoOrigemId;
    private Long estacaoDestinoId;

    public ViagemDto() {}

    public ViagemDto(Long id, LocalDateTime inicioViagem, LocalDateTime fimViagem,
                     Long clienteId, Long bicicletaId, Long estacaoOrigemId, Long estacaoDestinoId) {
        this.id = id;
        this.inicioViagem = inicioViagem;
        this.fimViagem = fimViagem;
        this.clienteId = clienteId;
        this.bicicletaId = bicicletaId;
        this.estacaoOrigemId = estacaoOrigemId;
        this.estacaoDestinoId = estacaoDestinoId;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getInicioViagem() { return inicioViagem; }
    public void setInicioViagem(LocalDateTime inicioViagem) { this.inicioViagem = inicioViagem; }

    public LocalDateTime getFimViagem() { return fimViagem; }
    public void setFimViagem(LocalDateTime fimViagem) { this.fimViagem = fimViagem; }

    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }

    public Long getBicicletaId() { return bicicletaId; }
    public void setBicicletaId(Long bicicletaId) { this.bicicletaId = bicicletaId; }

    public Long getEstacaoOrigemId() { return estacaoOrigemId; }
    public void setEstacaoOrigemId(Long estacaoOrigemId) { this.estacaoOrigemId = estacaoOrigemId; }

    public Long getEstacaoDestinoId() { return estacaoDestinoId; }
    public void setEstacaoDestinoId(Long estacaoDestinoId) { this.estacaoDestinoId = estacaoDestinoId; }
}
