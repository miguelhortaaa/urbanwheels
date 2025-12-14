package pt.ul.fc.css.urbanwheels.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import pt.ul.fc.css.urbanwheels.dto.EstacaoDto;

@Controller
@RequestMapping("/web/relatorios")
public class WebRelatorioController {

    @Autowired
    private RestTemplate restTemplate;

    @GetMapping
    public String showRelatorios(Model model) {
        try {
            // Estações com mais bicicletas disponíveis
            ResponseEntity<List<EstacaoDto>> estacoesResp = restTemplate.exchange(
                    "/api/relatorios/estacoes/mais-bicicletas-disponiveis",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<EstacaoDto>>() {}
            );
            model.addAttribute("estacoesMaisBicicletas", estacoesResp.getBody() != null ? estacoesResp.getBody() : List.of());

            // Clientes com mais viagens no último mês
            ResponseEntity<List<Map<String, Object>>> clientesResp = restTemplate.exchange(
                    "/api/relatorios/clientes/mais-viagens-ultimo-mes",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<Map<String, Object>>>() {}
            );
            model.addAttribute("clientesMaisViagens", clientesResp.getBody() != null ? clientesResp.getBody() : List.of());

            // Bicicleta com mais tempo em manutenção
            try {
                ResponseEntity<Map<String, Object>> bicicletaResp = restTemplate.exchange(
                        "/api/relatorios/bicicletas/mais-tempo-manutencao-ultimo-ano",
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference<Map<String, Object>>() {}
                );
                model.addAttribute("bicicletaMaisTempoManutencao", bicicletaResp.getBody());
            } catch (RestClientResponseException ex) {
                model.addAttribute("bicicletaMaisTempoManutencao", null);
            }

            // Admins com mais manutenções
            ResponseEntity<List<Map<String, Object>>> adminsResp = restTemplate.exchange(
                    "/api/relatorios/admins/mais-manutencoes",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<Map<String, Object>>>() {}
            );
            model.addAttribute("adminsMaisManutencoes", adminsResp.getBody() != null ? adminsResp.getBody() : List.of());

            return "relatorios";
        } catch (Exception ex) {
            model.addAttribute("error", "Erro ao carregar relatórios: " + ex.getMessage());
            model.addAttribute("estacoesMaisBicicletas", List.of());
            model.addAttribute("clientesMaisViagens", List.of());
            model.addAttribute("bicicletaMaisTempoManutencao", null);
            model.addAttribute("adminsMaisManutencoes", List.of());
            return "relatorios";
        }
    }
}


