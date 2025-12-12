package pt.ul.fc.css.urbanwheels.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PatchMapping;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import pt.ul.fc.css.urbanwheels.dto.BicicletaDto;
import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;
import pt.ul.fc.css.urbanwheels.services.BicicletaService;

/**
 * Controlador REST que expõe os endpoints das bicicletas.
 * Permite listar, criar, alterar estado e mover bicicletas.
 */
@RestController
@RequestMapping("/api/bicicletas")
@Api(value = "Bicicleta API", tags = "Bicicletas")
public class BicicletaController {

    @Autowired
    private BicicletaService bicicletaService;


    // Endpoint para listar todas as bicicletas
    @GetMapping
    @ApiOperation(value = "Listar todas as bicicletas", notes = "Retorna a lista de todas as bicicletas. Pode filtrar por estado usando query param.")
    public ResponseEntity<List<BicicletaDto>> getAllBicicletas(@RequestParam(value = "estado", required = false) EstadoBicicleta estado) {
        List<BicicletaDto> bicicletas;
        if (estado != null) {
            bicicletas = bicicletaService.getBicicletasByEstado(estado);
        } else {
            bicicletas = bicicletaService.getAllBicicletas();
        }
        return ResponseEntity.ok(bicicletas);
    }

    // Endpoint para obter detalhes de uma bicicleta
    @GetMapping("/{id}")
    @ApiOperation(value = "Obter detalhes de uma bicicleta", notes = "Retorna os detalhes de uma bicicleta pelo seu ID.")
    public ResponseEntity<BicicletaDto> getBicicletaById(@PathVariable Long id) {
        BicicletaDto dto = bicicletaService.getBicicletaById(id);
        return ResponseEntity.ok(dto);
    }


    // Endpoint para criar uma nova bicicleta
    @PostMapping
    @ApiOperation(value = "Criar bicicleta", notes = "Cria uma nova bicicleta e associa a uma estação se fornecida.")
    public ResponseEntity<BicicletaDto> createBicicleta(@RequestBody BicicletaDto bicicletaDto) {
        BicicletaDto saved = bicicletaService.createBicicleta(bicicletaDto);
        return ResponseEntity.ok(saved);
    }


    // Endpoint para alterar o estado de uma bicicleta
    @PatchMapping("/{id}/estado")
    @ApiOperation(value = "Alterar estado da bicicleta", notes = "Altera o estado de uma bicicleta pelo ID.")
    public ResponseEntity<BicicletaDto> changeEstado(@PathVariable Long id, @RequestParam EstadoBicicleta novoEstado) {
        BicicletaDto updated = bicicletaService.changeEstado(id, novoEstado);
        return ResponseEntity.ok(updated);
    }


    // Endpoint para mover uma bicicleta para outra estação
    @PatchMapping("/{id}/mover")
    @ApiOperation(
        value = "Mover bicicleta",
        notes = "Move uma bicicleta para outra estação pelo ID da estação. Se nenhuma estação for fornecida, a bicicleta será retirada da estação atual."
    )
    public ResponseEntity<BicicletaDto> moverBicicleta(@PathVariable Long id, @RequestParam(required = false) Long estacaoId) {
        BicicletaDto moved = bicicletaService.moverBicicleta(id, estacaoId);
        return ResponseEntity.ok(moved);
    }


    // Reservar bicicleta
    @PatchMapping("/{id}/reservar")
    @ApiOperation(value = "Reservar bicicleta", notes = "Altera o estado de uma bicicleta de DISPONIVEL para RESERVADA.")
    public ResponseEntity<BicicletaDto> reservar(@PathVariable Long id) {
        BicicletaDto dto = bicicletaService.reservarBicicleta(id);
        return ResponseEntity.ok(dto);
    }


    // Cancelar reserva
    @PatchMapping("/{id}/cancelar")
    @ApiOperation(value = "Cancelar reserva", notes = "Altera o estado de uma bicicleta de RESERVADA para DISPONIVEL.")
    public ResponseEntity<BicicletaDto> cancelarReserva(@PathVariable Long id) {
        BicicletaDto dto = bicicletaService.cancelarReserva(id);
        return ResponseEntity.ok(dto);
    }


}
