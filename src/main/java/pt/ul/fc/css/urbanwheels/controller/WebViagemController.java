package pt.ul.fc.css.urbanwheels.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import pt.ul.fc.css.urbanwheels.dto.ViagemDto;

@Controller
@RequestMapping("/web/viagens")
public class WebViagemController {

    @Autowired
    private RestTemplate restTemplate;

    // Listar todas as viagens
    @GetMapping
    public String listar(Model model) {

        ResponseEntity<List<ViagemDto>> resp = restTemplate.exchange(
                "/api/viagens",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<ViagemDto>>() {}
        );

        model.addAttribute("viagens",
                resp.getBody() != null ? resp.getBody() : List.of());

        return "viagens";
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
