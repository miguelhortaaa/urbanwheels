package pt.ul.fc.css.urbanwheels.controller;

import java.util.Map;
import java.util.Optional;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpSession;
import pt.ul.fc.css.urbanwheels.entities.Admin;
import pt.ul.fc.css.urbanwheels.entities.Utilizador;
import pt.ul.fc.css.urbanwheels.repository.AdminRepository;
import pt.ul.fc.css.urbanwheels.repository.UtilizadorRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/web")
public class WebAdminController {

    // Mock de admins válidos: email -> id
    private static final Map<String, Long> ADMINS = Map.of(
            "admin1@urbanwheels.pt", 1L,
            "admin2@urbanwheels.pt", 2L
    );

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private UtilizadorRepository utilizadorRepository;

    // Cria admins na base de dados se não existirem
    @PostConstruct
    public void initAdmins() {
        ADMINS.forEach((email, id) -> {
            if (adminRepository.findById(id).isEmpty()) {
                Admin admin = new Admin("Admin " + id, email);
                adminRepository.save(admin);
            }
        });
    }

    // Página de login
    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    // Processa login
    @PostMapping("/login")
    public String login(
            @RequestParam String email,
            @RequestParam String password, // aceita qualquer password
            HttpSession session,
            Model model) {

        // Verificar na base de dados se existe um admin com este email
        Optional<Utilizador> utilizadorOpt = utilizadorRepository.findByEmail(email);
        
        if (utilizadorOpt.isPresent() && utilizadorOpt.get() instanceof Admin) {
            Admin admin = (Admin) utilizadorOpt.get();
            session.setAttribute("adminId", admin.getId());
            session.setAttribute("adminEmail", admin.getEmail());
            return "redirect:/web/home";
        } else {
            model.addAttribute("error", "Email não encontrado ou inválido. Apenas admins podem fazer login aqui.");
            return "login";
        }
    }

    // Página home do admin
    @GetMapping("/home")
    public String showHome(HttpSession session, Model model) {
        Long adminId = (Long) session.getAttribute("adminId");
        String adminEmail = (String) session.getAttribute("adminEmail");

        if (adminId == null) {
            return "redirect:/web/login";
        }

        model.addAttribute("adminId", adminId);
        model.addAttribute("adminEmail", adminEmail);

        return "home";
    }

    // Logout
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/web/login";
    }
}
