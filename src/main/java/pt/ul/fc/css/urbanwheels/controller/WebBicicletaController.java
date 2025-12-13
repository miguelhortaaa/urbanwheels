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

import pt.ul.fc.css.urbanwheels.dto.BicicletaDto;
import pt.ul.fc.css.urbanwheels.dto.EstacaoDto;
import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;

@Controller
@RequestMapping("/web/bicicletas")
public class WebBicicletaController {

    @Autowired
    private RestTemplate restTemplate;

    // Lista de bicicletas (opcionalmente filtradas por estado)
    @GetMapping
    public String showBicicletas(
            @RequestParam(value = "estado", required = false) EstadoBicicleta estado,
            Model model) {

        String url = "/api/bicicletas";
        if (estado != null) {
            url += "?estado=" + estado;
            model.addAttribute("estadoSelecionado", estado);
        }

        ResponseEntity<List<BicicletaDto>> resp = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<BicicletaDto>>() {}
        );

        List<BicicletaDto> bicicletas = resp.getBody() != null ? resp.getBody() : List.of();
        bicicletas.forEach(b -> {
            if (b.getManutencoesId() == null) {
                b.setManutencoesId(List.of());
            }
        });
        model.addAttribute("bicicletas", bicicletas);

        model.addAttribute("estados", EstadoBicicleta.values());

        return "bicicletas";
    }

    // Formulário para criar bicicleta
    @GetMapping("/new")
    public String showCreateForm(Model model) {

        ResponseEntity<List<EstacaoDto>> resp = restTemplate.exchange(
                "/api/estacoes",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<EstacaoDto>>() {}
        );

        model.addAttribute("estacoes",
                resp.getBody() != null ? resp.getBody() : List.of());

        return "bicicleta-form";
    }

    // Criar bicicleta
    @PostMapping
    public String createBicicleta(
            @RequestParam String modelo,
            @RequestParam Long estacaoId,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (estacaoId == null) {
            model.addAttribute("error", "É obrigatório associar a bicicleta a uma estação.");
            return showCreateForm(model);
        }

        try {
            BicicletaDto dto = new BicicletaDto();
            dto.setModelo(modelo);
            dto.setEstado(EstadoBicicleta.DISPONIVEL);
            dto.setEstacaoAssociadaId(estacaoId);

            restTemplate.postForEntity("/api/bicicletas", dto, BicicletaDto.class);

            redirectAttributes.addFlashAttribute("message", "Bicicleta criada com sucesso.");
            return "redirect:/web/bicicletas";

        } catch (RestClientResponseException ex) {
            model.addAttribute("error", ex.getResponseBodyAsString());
            return showCreateForm(model);
        }
    }

    // Detalhes de uma bicicleta
    @GetMapping("/{id}")
    public String showDetails(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            BicicletaDto bicicleta = restTemplate.getForObject("/api/bicicletas/" + id, BicicletaDto.class);
            if (bicicleta.getManutencoesId() == null) {
                bicicleta.setManutencoesId(List.of());
            }
            model.addAttribute("bicicleta", bicicleta);

            return "bicicleta-details";

        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", "Erro ao obter bicicleta.");
            return "redirect:/web/bicicletas";
        }
    }
}
