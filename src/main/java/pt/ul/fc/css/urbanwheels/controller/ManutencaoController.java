package pt.ul.fc.css.urbanwheels.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.ul.fc.css.urbanwheels.dto.ManutencaoDto;
import pt.ul.fc.css.urbanwheels.services.ManutencaoService;

@RestController
@RequestMapping("/api/manutencoes")
@Tag(name = "Manutenções", description = "API para gestão de manutenções (apenas Admin)")
public class ManutencaoController {

  @Autowired private ManutencaoService manutencaoService;

  @PostMapping("/iniciar")
  @Operation(
      summary = "Iniciar manutenção",
      description = "Administrador inicia uma manutenção numa bicicleta.")
  public ResponseEntity<ManutencaoDto> iniciar(
      @RequestParam Long adminId,
      @RequestParam Long bicicletaId,
      @RequestParam String descricao,
      @RequestParam double custo) {

    ManutencaoDto dto = manutencaoService.iniciarManutencao(adminId, bicicletaId, descricao, custo);
    return ResponseEntity.ok(dto);
  }

  @PostMapping("/finalizar")
  @Operation(
      summary = "Finalizar manutenção",
      description = "Administrador finaliza a manutenção em curso de uma bicicleta.")
  public ResponseEntity<ManutencaoDto> finalizar(
      @RequestParam Long adminId, @RequestParam Long bicicletaId) {

    ManutencaoDto dto = manutencaoService.finalizarManutencao(adminId, bicicletaId);
    return ResponseEntity.ok(dto);
  }
}
