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
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.client.RestClientResponseException;

import pt.ul.fc.css.urbanwheels.dto.EstacaoDto;

@Controller
public class WebEstacaoController {

    @Autowired
    private RestTemplate restTemplate;

    // lista das estações
    @GetMapping("/web/estacoes")
    public String showEstacoes(Model model) {
        ResponseEntity<List<EstacaoDto>> resp = restTemplate.exchange(
                "/api/estacoes",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<EstacaoDto>>() {}
        );
        List<EstacaoDto> estacoes = resp.getBody() != null ? resp.getBody() : List.of(); // linha do chat que serve para problema de null que pode acontecer ao inicializar a lista
        model.addAttribute("estacoes", estacoes);
        return "estacoes";
    }

    // formulário de criação de estações
    @GetMapping("/web/estacoes/new")
    public String showEstacaoForm(Model model) {
        return "estacao-form";
    }

    // criar nova estação
    @PostMapping("/web/estacoes")
    public String createEstacao(@RequestParam("nome") String nome,
                                @RequestParam("latitude") double latitude,
                                @RequestParam("longitude") double longitude,
                                @RequestParam("capacidadeMaxima") int capacidadeMaxima,
                                RedirectAttributes redirectAttributes,
                                Model model) {

        try {
            EstacaoDto dto = new EstacaoDto(
                    null,
                    nome,
                    latitude,
                    longitude,
                    capacidadeMaxima,
                    null 
            );

            restTemplate.postForEntity("/api/estacoes", dto, EstacaoDto.class);

            redirectAttributes.addFlashAttribute("message", "Estação criada com sucesso.");
            return "redirect:/web/estacoes";

        } catch (Exception ex) {
            model.addAttribute("error", ex.getMessage());
            repopulateForm(model, nome, latitude, longitude, capacidadeMaxima);
            return "estacao-form";
        }
    }
    // Helper para repopular o formulário em caso de erro
    private void repopulateForm(Model model, String nome, double latitude, double longitude, int capacidadeMaxima) {
        model.addAttribute("nome", nome);
        model.addAttribute("latitude", latitude);
        model.addAttribute("longitude", longitude);
        model.addAttribute("capacidadeMaxima", capacidadeMaxima);
    }


    // detalhes de uma estação
    @GetMapping("/web/estacoes/{id}")
    public String showEstacaoDetails(@PathVariable("id") long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            EstacaoDto estacao = restTemplate.getForObject("/api/estacoes/" + id, EstacaoDto.class);

            if (estacao == null) {
                redirectAttributes.addFlashAttribute("error", "Estação não encontrada.");
                return "redirect:/web/estacoes";
            }

            model.addAttribute("estacao", estacao);
            return "estacao-details";

        } catch (RestClientResponseException ex) {
            // para casos 404/400/500 seren distingidos
            redirectAttributes.addFlashAttribute("error", ex.getResponseBodyAsString() != null && !ex.getResponseBodyAsString().isBlank()? ex.getResponseBodyAsString():
             "Erro ao obter detalhes da estação.");
            return "redirect:/web/estacoes";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", "Erro inesperado ao obter detalhes da estação.");
            return "redirect:/web/estacoes";
        }
    }

}
