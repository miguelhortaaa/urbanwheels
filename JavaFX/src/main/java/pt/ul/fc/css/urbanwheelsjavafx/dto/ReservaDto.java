package pt.ul.fc.css.urbanwheelsjavafx.dto;

// import java.time.LocalDateTime;

/**
 * Data Transfer Object para a entidade Reserva.
 */
public class ReservaDto {

    private Long id;
    private Long clienteId;
    private Long bicicletaId;
    private String dataReserva; // LocalDateTime pode dar problemas com Jackson no JavaFX

    public ReservaDto() {}

    public ReservaDto(Long id, Long clienteId, Long bicicletaId, String dataReserva) {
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

    public String getDataReserva() { return dataReserva; }
    public void setDataReserva(String dataReserva) { this.dataReserva = dataReserva; }
}

