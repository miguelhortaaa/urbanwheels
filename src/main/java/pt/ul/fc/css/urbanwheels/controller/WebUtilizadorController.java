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

import pt.ul.fc.css.urbanwheels.dto.AdminDto;
import pt.ul.fc.css.urbanwheels.dto.ClienteDto;
import pt.ul.fc.css.urbanwheels.enums.TipoSubscricao;

@Controller
@RequestMapping("/web/utilizadores")
public class WebUtilizadorController {

    @Autowired
    private RestTemplate restTemplate;

    // Lista de utilizadores (filtrados por tipo se fornecido)
    @GetMapping
    public String showUtilizadores(
            @RequestParam(value = "tipo", required = false) String tipo,
            Model model) {

        try {
            List<ClienteDto> clientes = null;
            List<AdminDto> admins = null;
            
            if ("cliente".equals(tipo)) {
                ResponseEntity<List<ClienteDto>> resp = restTemplate.exchange(
                        "/api/utilizadores/clientes",
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference<List<ClienteDto>>() {}
                );
                clientes = resp.getBody() != null ? resp.getBody() : List.of();
                model.addAttribute("tipoSelecionado", "cliente");
            } else if ("admin".equals(tipo)) {
                ResponseEntity<List<AdminDto>> resp = restTemplate.exchange(
                        "/api/utilizadores/admins",
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference<List<AdminDto>>() {}
                );
                admins = resp.getBody() != null ? resp.getBody() : List.of();
                model.addAttribute("tipoSelecionado", "admin");
            } else {
                // Buscar ambos os tipos
                ResponseEntity<List<ClienteDto>> clientesResp = restTemplate.exchange(
                        "/api/utilizadores/clientes",
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference<List<ClienteDto>>() {}
                );
                clientes = clientesResp.getBody() != null ? clientesResp.getBody() : List.of();
                
                ResponseEntity<List<AdminDto>> adminsResp = restTemplate.exchange(
                        "/api/utilizadores/admins",
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference<List<AdminDto>>() {}
                );
                admins = adminsResp.getBody() != null ? adminsResp.getBody() : List.of();
            }

            model.addAttribute("clientes", clientes != null ? clientes : List.of());
            model.addAttribute("admins", admins != null ? admins : List.of());
            
            return "utilizadores";
        } catch (Exception ex) {
            model.addAttribute("error", "Erro ao carregar utilizadores: " + ex.getMessage());
            model.addAttribute("clientes", List.<ClienteDto>of());
            model.addAttribute("admins", List.<AdminDto>of());
            return "utilizadores";
        }
    }

    // Formulário para criar cliente
    @GetMapping("/clientes/new")
    public String showCreateClienteForm(Model model) {
        model.addAttribute("tiposSubscricao", TipoSubscricao.values());
        return "utilizador-form-cliente";
    }

    // Formulário para criar admin
    @GetMapping("/admins/new")
    public String showCreateAdminForm(Model model) {
        return "utilizador-form-admin";
    }

    // Criar cliente
    @PostMapping("/clientes")
    public String createCliente(
            @RequestParam String nome,
            @RequestParam String email,
            @RequestParam TipoSubscricao subscricao,
            RedirectAttributes redirectAttributes,
            Model model) {

        try {
            restTemplate.postForEntity(
                    "/api/utilizadores/clientes?nome=" + nome + "&email=" + email + "&subscricao=" + subscricao,
                    null,
                    ClienteDto.class
            );

            redirectAttributes.addFlashAttribute("message", "Cliente criado com sucesso.");
            return "redirect:/web/utilizadores";

        } catch (RestClientResponseException ex) {
            model.addAttribute("error", ex.getResponseBodyAsString());
            model.addAttribute("tiposSubscricao", TipoSubscricao.values());
            model.addAttribute("nome", nome);
            model.addAttribute("email", email);
            return "utilizador-form-cliente";
        }
    }

    // Criar admin
    @PostMapping("/admins")
    public String createAdmin(
            @RequestParam String nome,
            @RequestParam String email,
            RedirectAttributes redirectAttributes,
            Model model) {

        try {
            restTemplate.postForEntity(
                    "/api/utilizadores/admins?nome=" + nome + "&email=" + email,
                    null,
                    AdminDto.class
            );

            redirectAttributes.addFlashAttribute("message", "Admin criado com sucesso.");
            return "redirect:/web/utilizadores";

        } catch (RestClientResponseException ex) {
            model.addAttribute("error", ex.getResponseBodyAsString());
            model.addAttribute("nome", nome);
            model.addAttribute("email", email);
            return "utilizador-form-admin";
        }
    }

    // Detalhes de um cliente
    @GetMapping("/clientes/{id}")
    public String showClienteDetails(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            ClienteDto cliente = restTemplate.getForObject("/api/utilizadores/clientes/" + id, ClienteDto.class);
            if (cliente != null) {
                if (cliente.getViagensIds() == null) {
                    cliente.setViagensIds(List.of());
                }
                model.addAttribute("utilizador", cliente);
                model.addAttribute("tipo", "cliente");
                return "utilizador-details";
            } else {
                redirectAttributes.addFlashAttribute("error", "Cliente não encontrado.");
                return "redirect:/web/utilizadores";
            }
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", "Erro ao obter detalhes do cliente.");
            return "redirect:/web/utilizadores";
        }
    }

    // Detalhes de um admin
    @GetMapping("/admins/{id}")
    public String showAdminDetails(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            AdminDto admin = restTemplate.getForObject("/api/utilizadores/admins/" + id, AdminDto.class);
            if (admin != null) {
                if (admin.getManutencoesIds() == null) {
                    admin.setManutencoesIds(List.of());
                }
                model.addAttribute("utilizador", admin);
                model.addAttribute("tipo", "admin");
                return "utilizador-details";
            } else {
                redirectAttributes.addFlashAttribute("error", "Admin não encontrado.");
                return "redirect:/web/utilizadores";
            }
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", "Erro ao obter detalhes do admin.");
            return "redirect:/web/utilizadores";
        }
    }
}

