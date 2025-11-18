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

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import pt.ul.fc.css.urbanwheels.dto.EstacaoDto;
import pt.ul.fc.css.urbanwheels.services.EstacaoService;



/**
 * Controlador REST que expõe os endpoints das estações.
 * endpoints permitem a lógica de negócio passar para a camada de serviço.
 */
@RestController
@RequestMapping("/api/estacoes")
@Api(value = "Estacao API", tags = "Estacoes")
public class EstacaoController {

    @Autowired
    private EstacaoService estacaoService;


    // Endpoint para listar todas as estações
    @GetMapping
    @ApiOperation(value = "Listar todas as estações", notes = "Retorna a lista de todas as estações.")
    public ResponseEntity<List<EstacaoDto>> getAllEstacoes() {
        List<EstacaoDto> estacoes = estacaoService.getAllEstacoes();
        return ResponseEntity.ok(estacoes);
    }


    // Endpoint para obter detalhes de uma estação por ID
    @GetMapping("/{id}")
    @ApiOperation(value = "Obter detalhes de uma estação", notes = "Retorna a estação com o ID dado.")
    public ResponseEntity<EstacaoDto> getEstacaoById(@PathVariable("id") Long id) {
        EstacaoDto dto = estacaoService.getEstacaoById(id);
        if (dto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(dto);
    }

    // Endpoint para criar uma nova estação
    @PostMapping
    @ApiOperation(value = "Criar estação", notes = "Cria uma nova estação e devolve a estação criada.")
    public ResponseEntity<EstacaoDto> createEstacao(@RequestBody EstacaoDto estacaoDto) {
        EstacaoDto saved = estacaoService.createEstacao(estacaoDto);
        return ResponseEntity.ok(saved);
    }
}
