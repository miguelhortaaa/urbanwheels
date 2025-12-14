package pt.ul.fc.css.urbanwheels.dto;

import java.time.LocalDateTime;

/**
 * Data Transfer Object para a entidade Reserva.
 */
public class ReservaDto {

    private Long id;
    private Long clienteId;
    private Long bicicletaId;
    private LocalDateTime dataReserva;

    public ReservaDto() {}

    public ReservaDto(Long id, Long clienteId, Long bicicletaId, LocalDateTime dataReserva) {
        this.id = id;
        this.clienteId = clienteId;
        this.bicicletaId = bicicletaId;
        this.dataReserva = dataReserva;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }

    public Long getBicicletaId() { return bicicletaId; }
    public void setBicicletaId(Long bicicletaId) { this.bicicletaId = bicicletaId; }

    public LocalDateTime getDataReserva() { return dataReserva; }
    public void setDataReserva(LocalDateTime dataReserva) { this.dataReserva = dataReserva; }
}

