package pt.ul.fc.css.urbanwheels.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import pt.ul.fc.css.urbanwheels.dto.EstacaoDto;

@Controller
public class WebEstacaoController {

    @Autowired
    private RestTemplate restTemplate;

    // lista das estações
    @GetMapping("/web/estacoes")
    public String showEstacoes(Model model) {
        ResponseEntity<List<EstacaoDto>> resp = restTemplate.exchange(
                "/api/estacos",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<EstacaoDto>>() {}
        );

        model.addAttribute("estacoes", resp.getBody());
        return "estacoes";
    }

    // formulário de criação de estações
    @GetMapping("web/estacoes/new")
    public String showEstacaoForm(Model model) {
        return "estacao-form";
    }

}
