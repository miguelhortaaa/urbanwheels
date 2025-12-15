package pt.ul.fc.css.urbanwheels.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import pt.ul.fc.css.urbanwheels.dto.AdminDto;
import pt.ul.fc.css.urbanwheels.dto.ClienteDto;
import pt.ul.fc.css.urbanwheels.enums.TipoSubscricao;
import pt.ul.fc.css.urbanwheels.services.UtilizadorService;

/**
 * Controlador REST para gerir utilizadores (clientes e administradores).
 */
@RestController
@RequestMapping("/api/utilizadores")
@Tag(name = "Utilizadores", description = "API para gestão de utilizadores")
public class UtilizadorController {

    @Autowired
    private UtilizadorService utilizadorService;

    // H. Registar novo cliente
    @PostMapping("/clientes")
    @Operation(summary = "Registar cliente", description = "Regista um novo cliente no sistema.")
    public ResponseEntity<ClienteDto> registarCliente(
            @RequestParam String nome,
            @RequestParam String email,
            @RequestParam TipoSubscricao subscricao) {

        ClienteDto dto = utilizadorService.registarCliente(nome, email, subscricao);
        return ResponseEntity.ok(dto);
    }

    // H. Registar novo admin
    @PostMapping("/admins")
    @Operation(summary = "Registar admin", description = "Regista um novo administrador no sistema.")
    public ResponseEntity<AdminDto> registarAdmin(
            @RequestParam String nome,
            @RequestParam String email) {

        AdminDto dto = utilizadorService.registarAdmin(nome, email);
        return ResponseEntity.ok(dto);
    }

    // I. Listar todos os utilizadores
    @GetMapping
    @Operation(summary = "Listar utilizadores", description = "Lista todos os utilizadores (clientes e admins).")
    public ResponseEntity<List<Object>> listarTodos() {
        List<Object> utilizadores = utilizadorService.listarTodosUtilizadores();
        return ResponseEntity.ok(utilizadores);
    }

    // I. Listar apenas clientes
    @GetMapping("/clientes")
    @Operation(summary = "Listar clientes", description = "Lista todos os clientes.")
    public ResponseEntity<List<ClienteDto>> listarClientes() {
        List<ClienteDto> clientes = utilizadorService.listarClientes();
        return ResponseEntity.ok(clientes);
    }

    // I. Listar apenas admins
    @GetMapping("/admins")
    @Operation(summary = "Listar admins", description = "Lista todos os administradores.")
    public ResponseEntity<List<AdminDto>> listarAdmins() {
        List<AdminDto> admins = utilizadorService.listarAdmins();
        return ResponseEntity.ok(admins);
    }

    // J. Obter detalhes de um cliente (com histórico de viagens)
    @GetMapping("/clientes/{id}")
    @Operation(summary = "Detalhes do cliente", description = "Obtém os detalhes de um cliente incluindo histórico de viagens.")
    public ResponseEntity<ClienteDto> getClienteById(@PathVariable Long id) {
        ClienteDto dto = utilizadorService.getClienteById(id);
        return ResponseEntity.ok(dto);
    }

    // J. Obter detalhes de um admin
    @GetMapping("/admins/{id}")
    @Operation(summary = "Detalhes do admin", description = "Obtém os detalhes de um administrador.")
    public ResponseEntity<AdminDto> getAdminById(@PathVariable Long id) {
        AdminDto dto = utilizadorService.getAdminById(id);
        return ResponseEntity.ok(dto);
    }

    // Login de cliente (mock - qualquer password é aceite, mas apenas clientes)
    @PostMapping("/clientes/login")
    @Operation(summary = "Login cliente", description = "Faz login de um cliente por email. Qualquer password é aceite (mock).")
    public ResponseEntity<ClienteDto> loginCliente(@RequestParam String email) {
        ClienteDto dto = utilizadorService.loginCliente(email);
        return ResponseEntity.ok(dto);
    }
}
