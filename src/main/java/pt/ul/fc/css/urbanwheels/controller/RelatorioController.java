package pt.ul.fc.css.urbanwheels.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import pt.ul.fc.css.urbanwheels.dto.EstacaoDto;
import pt.ul.fc.css.urbanwheels.services.RelatorioService;

/**
 * Controlador REST para relatórios e estatísticas.
 */
@RestController
@RequestMapping("/api/relatorios")
@Tag(name = "Relatórios", description = "API para consultas e estatísticas")
public class RelatorioController {

    @Autowired
    private RelatorioService relatorioService;

    @GetMapping("/estacoes/mais-bicicletas-disponiveis")
    @Operation(
            summary = "Estações com mais bicicletas disponíveis",
            description = "Retorna as estações ordenadas por número de bicicletas disponíveis (Admin e Cliente)."
    )
    public ResponseEntity<List<EstacaoDto>> getEstacoesComMaisBicicletasDisponiveis() {
        List<EstacaoDto> estacoes = relatorioService.getEstacoesComMaisBicicletasDisponiveis();
        return ResponseEntity.ok(estacoes);
    }

    @GetMapping("/clientes/mais-viagens-ultimo-mes")
    @Operation(
            summary = "Clientes com mais viagens no último mês",
            description = "Retorna os clientes que fizeram mais viagens no último mês (apenas Admin)."
    )
    public ResponseEntity<List<Map<String, Object>>> getClientesComMaisViagensUltimoMes() {
        List<Map<String, Object>> clientes = relatorioService.getClientesComMaisViagensUltimoMes();
        return ResponseEntity.ok(clientes);
    }

    @GetMapping("/clientes/{clienteId}/estacao-mais-utilizada")
    @Operation(
            summary = "Estação mais utilizada por cliente",
            description = "Retorna a estação mais utilizada por um cliente específico (apenas Admin)."
    )
    public ResponseEntity<Map<String, Object>> getEstacaoMaisUtilizadaPorCliente(@PathVariable Long clienteId) {
        Map<String, Object> resultado = relatorioService.getEstacaoMaisUtilizadaPorCliente(clienteId);
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/bicicletas/mais-tempo-manutencao-ultimo-ano")
    @Operation(
            summary = "Bicicleta com mais tempo em manutenção",
            description = "Retorna a bicicleta que esteve mais tempo em manutenção no último ano (Admin e Cliente)."
    )
    public ResponseEntity<Map<String, Object>> getBicicletaComMaisTempoManutencaoUltimoAno() {
        Map<String, Object> resultado = relatorioService.getBicicletaComMaisTempoManutencaoUltimoAno();
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/admins/mais-manutencoes")
    @Operation(
            summary = "Admins com mais manutenções",
            description = "Retorna os administradores que registaram mais manutenções no último mês (apenas Admin)."
    )
    public ResponseEntity<List<Map<String, Object>>> getAdminsComMaisManutencoes() {
        List<Map<String, Object>> admins = relatorioService.getAdminsComMaisManutencoes();
        return ResponseEntity.ok(admins);
    }
}
