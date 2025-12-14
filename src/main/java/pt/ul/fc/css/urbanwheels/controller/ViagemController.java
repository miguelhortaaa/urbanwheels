package pt.ul.fc.css.urbanwheels.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import pt.ul.fc.css.urbanwheels.dto.ReservaDto;
import pt.ul.fc.css.urbanwheels.dto.ViagemDto;
import pt.ul.fc.css.urbanwheels.services.ViagemService;
import pt.ul.fc.css.urbanwheels.services.ReservaService;

/**
 * Controlador REST para gerir viagens.
 */
@RestController
@RequestMapping("/api/viagens")
@Tag(name = "Viagens", description = "API para gestão de viagens")
public class ViagemController {

    @Autowired
    private ViagemService viagemService;

    @Autowired
    private ReservaService reservaService;

    // K. Levantar bicicleta (iniciar viagem)
    @PostMapping("/levantar")
    @Operation(
            summary = "Levantar bicicleta",
            description = "Cliente levanta uma bicicleta de uma estação e inicia uma viagem."
    )
    public ResponseEntity<ViagemDto> levantarBicicleta(
            @RequestParam Long clienteId,
            @RequestParam Long bicicletaId,
            @RequestParam Long estacaoId) {

        ViagemDto dto = viagemService.levantarBicicleta(clienteId, bicicletaId, estacaoId);
        return ResponseEntity.ok(dto);
    }

    // L. Entregar bicicleta (terminar viagem)
    @PostMapping("/entregar")
    @Operation(
            summary = "Entregar bicicleta",
            description = "Cliente entrega uma bicicleta numa estação e termina a viagem."
    )
    public ResponseEntity<ViagemDto> entregarBicicleta(
            @RequestParam Long clienteId,
            @RequestParam Long estacaoDestinoId) {

        ViagemDto dto = viagemService.entregarBicicleta(clienteId, estacaoDestinoId);
        return ResponseEntity.ok(dto);
    }

    // Listar todas as viagens
    @GetMapping
    @Operation(summary = "Listar viagens", description = "Lista todas as viagens registadas.")
    public ResponseEntity<List<ViagemDto>> listarViagens() {
        List<ViagemDto> viagens = viagemService.listarViagens();
        return ResponseEntity.ok(viagens);
    }

    // Obter detalhes de uma viagem
    @GetMapping("/{id}")
    @Operation(summary = "Detalhes da viagem", description = "Obtém os detalhes de uma viagem específica.")
    public ResponseEntity<ViagemDto> getViagemById(@PathVariable Long id) {
        ViagemDto dto = viagemService.getViagemById(id);
        return ResponseEntity.ok(dto);
    }

    // Listar viagens de um cliente
    @GetMapping("/cliente/{clienteId}")
    @Operation(
            summary = "Viagens por cliente",
            description = "Lista todas as viagens de um cliente específico."
    )
    public ResponseEntity<List<ViagemDto>> listarViagensPorCliente(@PathVariable Long clienteId) {
        List<ViagemDto> viagens = viagemService.listarViagensPorCliente(clienteId);
        return ResponseEntity.ok(viagens);
    }

    // Listar viagens entre duas estações
    @GetMapping("/estacoes")
    @Operation(
            summary = "Viagens entre estações",
            description = "Lista viagens que começaram numa estação e terminaram noutra."
    )
    public ResponseEntity<List<ViagemDto>> listarViagensPorEstacoes(
            @RequestParam Long origemId,
            @RequestParam Long destinoId) {

        List<ViagemDto> viagens = viagemService.listarViagensPorEstacoes(origemId, destinoId);
        return ResponseEntity.ok(viagens);
    }

    // M. Reservar bicicleta
    @PostMapping("/reservar")
    @Operation(
            summary = "Reservar bicicleta",
            description = "Cliente reserva uma bicicleta de uma estação. O cliente só pode ter uma reserva ativa por vez."
    )
    public ResponseEntity<ReservaDto> reservarBicicleta(
            @RequestParam Long clienteId,
            @RequestParam Long bicicletaId,
            @RequestParam Long estacaoId) {

        ReservaDto dto = viagemService.reservarBicicleta(clienteId, bicicletaId, estacaoId);
        return ResponseEntity.ok(dto);
    }

    // N. Cancelar reserva
    @PostMapping("/cancelar-reserva")
    @Operation(
            summary = "Cancelar reserva",
            description = "Cliente cancela a sua reserva ativa. Cancela a única reserva que o cliente tiver."
    )
    public ResponseEntity<String> cancelarReserva(
            @RequestParam Long clienteId) {

        viagemService.cancelarReserva(clienteId);
        return ResponseEntity.ok("Reserva cancelada com sucesso.");
    }

    // Retorna a reserva ativa do cliente
    @GetMapping("/reservas/ativa")
    public ResponseEntity<ReservaDto> getReservaAtiva(@RequestParam Long clienteId) {
        ReservaDto dto = reservaService.getReservaAtiva(clienteId);
        return ResponseEntity.ok(dto);
    }

    // Retorna viagens ativas do cliente
    @GetMapping("/viagens/ativas")
    public ResponseEntity<List<ViagemDto>> getViagensAtivas(@RequestParam Long clienteId) {
        List<ViagemDto> viagens = viagemService.getViagensAtivas(clienteId);
        return ResponseEntity.ok(viagens);
    }

}
