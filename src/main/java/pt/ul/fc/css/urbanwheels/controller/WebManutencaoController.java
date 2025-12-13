package pt.ul.fc.css.urbanwheels.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/web/manutencoes")
public class WebManutencaoController {

    @Autowired
    private RestTemplate restTemplate;

    // Formulário iniciar manutenção
    @GetMapping("/new")
    public String showForm(
            @RequestParam Long bicicletaId,
            HttpSession session,
            Model model) {

        Long adminId = (Long) session.getAttribute("adminId");
        if (adminId == null) {
            return "redirect:/web/login";
        }

        model.addAttribute("bicicletaId", bicicletaId);
        model.addAttribute("adminId", adminId);
        return "manutencao-form";
    }

    // Iniciar manutenção
    @PostMapping("/iniciar")
    public String iniciar(
            @RequestParam Long bicicletaId,
            @RequestParam String descricao,
            @RequestParam double custo,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long adminId = (Long) session.getAttribute("adminId");
        if (adminId == null) {
            redirectAttributes.addFlashAttribute("error", "Admin não logado.");
            return "redirect:/web/login";
        }

        try {
            restTemplate.postForEntity(
                    "/api/manutencoes/iniciar?adminId=" + adminId +
                            "&bicicletaId=" + bicicletaId +
                            "&descricao=" + descricao +
                            "&custo=" + custo,
                    null,
                    Object.class
            );

            redirectAttributes.addFlashAttribute(
                    "message", "Manutenção iniciada com sucesso.");
            return "redirect:/web/bicicletas/" + bicicletaId;

        } catch (RestClientResponseException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getResponseBodyAsString());
            return "redirect:/web/bicicletas";
        }
    }

    // Finalizar manutenção
    @PostMapping("/finalizar")
    public String finalizar(
            @RequestParam Long bicicletaId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long adminId = (Long) session.getAttribute("adminId");
        if (adminId == null) {
            redirectAttributes.addFlashAttribute("error", "Admin não logado.");
            return "redirect:/web/login";
        }

        try {
            restTemplate.postForEntity(
                    "/api/manutencoes/finalizar?adminId=" + adminId +
                            "&bicicletaId=" + bicicletaId,
                    null,
                    Object.class
            );

            redirectAttributes.addFlashAttribute(
                    "message", "Manutenção finalizada.");
            return "redirect:/web/bicicletas/" + bicicletaId;

        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", "Erro ao finalizar manutenção.");
            return "redirect:/web/bicicletas";
        }
    }
}
