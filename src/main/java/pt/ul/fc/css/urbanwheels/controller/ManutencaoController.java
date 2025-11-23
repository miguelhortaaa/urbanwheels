package pt.ul.fc.css.urbanwheels.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pt.ul.fc.css.urbanwheels.dto.ManutencaoDto;
import pt.ul.fc.css.urbanwheels.services.ManutencaoService;

@RestController
@RequestMapping("/api/manutencoes")
public class ManutencaoController {

    @Autowired
    private ManutencaoService manutencaoService;

    @PostMapping("/iniciar")
    public ResponseEntity<ManutencaoDto> iniciar(
            @RequestParam Long bicicletaId,
            @RequestParam String descricao,
            @RequestParam double custo) {

        ManutencaoDto dto = manutencaoService.iniciarManutencao(bicicletaId, descricao, custo);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/finalizar")
    public ResponseEntity<ManutencaoDto> finalizar(@RequestParam Long bicicletaId) {
        ManutencaoDto dto = manutencaoService.finalizarManutencao(bicicletaId);
        return ResponseEntity.ok(dto);
    }

}
