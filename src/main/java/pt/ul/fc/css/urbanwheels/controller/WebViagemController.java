package pt.ul.fc.css.urbanwheels.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import pt.ul.fc.css.urbanwheels.dto.ViagemDto;

@Controller
@RequestMapping("/web/viagens")
public class WebViagemController {

    @Autowired
    private RestTemplate restTemplate;

    // Listar viagens (opcionalmente filtradas por cliente ou entre estações)
    @GetMapping
    public String listar(
            @RequestParam(value = "clienteId", required = false) Long clienteId,
            @RequestParam(value = "origemId", required = false) Long origemId,
            @RequestParam(value = "destinoId", required = false) Long destinoId,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            String url = "/api/viagens";
            List<ViagemDto> viagens = List.of();

            if (clienteId != null) {
                // Filtrar por cliente
                try {
                    ResponseEntity<List<ViagemDto>> resp = restTemplate.exchange(
                            "/api/viagens/cliente/" + clienteId,
                            HttpMethod.GET,
                            null,
                            new ParameterizedTypeReference<List<ViagemDto>>() {}
                    );
                    viagens = resp.getBody() != null ? resp.getBody() : List.of();
                    model.addAttribute("clienteId", clienteId);
                } catch (RestClientResponseException ex) {
                    // Se der erro (cliente não existe ou é admin), mostrar mensagem
                    model.addAttribute("error", "Cliente com ID " + clienteId + " não encontrado ou não é um cliente válido.");
                    model.addAttribute("clienteId", clienteId);
                }
            } else if (origemId != null && destinoId != null) {
                // Filtrar entre estações
                try {
                    ResponseEntity<List<ViagemDto>> resp = restTemplate.exchange(
                            "/api/viagens/estacoes?origemId=" + origemId + "&destinoId=" + destinoId,
                            HttpMethod.GET,
                            null,
                            new ParameterizedTypeReference<List<ViagemDto>>() {}
                    );
                    viagens = resp.getBody() != null ? resp.getBody() : List.of();
                    model.addAttribute("origemId", origemId);
                    model.addAttribute("destinoId", destinoId);
                } catch (RestClientResponseException ex) {
                    model.addAttribute("error", "Erro ao filtrar viagens entre estações: " + 
                            (ex.getResponseBodyAsString() != null ? ex.getResponseBodyAsString() : ex.getMessage()));
                    model.addAttribute("origemId", origemId);
                    model.addAttribute("destinoId", destinoId);
                }
            } else {
                // Listar todas
                ResponseEntity<List<ViagemDto>> resp = restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference<List<ViagemDto>>() {}
                );
                viagens = resp.getBody() != null ? resp.getBody() : List.of();
            }

            // Obter lista de estações para filtros
            ResponseEntity<List<pt.ul.fc.css.urbanwheels.dto.EstacaoDto>> estacoesResp = restTemplate.exchange(
                    "/api/estacoes",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<pt.ul.fc.css.urbanwheels.dto.EstacaoDto>>() {}
            );
            model.addAttribute("estacoes", estacoesResp.getBody() != null ? estacoesResp.getBody() : List.of());

            model.addAttribute("viagens", viagens);
            return "viagens";
        } catch (Exception ex) {
            model.addAttribute("error", "Erro ao carregar viagens: " + ex.getMessage());
            model.addAttribute("viagens", List.of());
            model.addAttribute("estacoes", List.of());
            return "viagens";
        }
    }

    // Detalhes de uma viagem
    @GetMapping("/{id}")
    public String detalhes(@PathVariable Long id, Model model) {

        ViagemDto viagem =
                restTemplate.getForObject("/api/viagens/" + id, ViagemDto.class);

        model.addAttribute("viagem", viagem);
        return "viagem-details";
    }
}
