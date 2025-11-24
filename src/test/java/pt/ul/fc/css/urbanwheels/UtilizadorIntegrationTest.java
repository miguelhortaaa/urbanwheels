package pt.ul.fc.css.urbanwheels;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pt.ul.fc.css.urbanwheels.entities.Admin;
import pt.ul.fc.css.urbanwheels.entities.Cliente;
import pt.ul.fc.css.urbanwheels.enums.TipoSubscricao;
import pt.ul.fc.css.urbanwheels.repository.UtilizadorRepository;
import pt.ul.fc.css.urbanwheels.repository.ViagemRepository;

@SpringBootTest
@AutoConfigureMockMvc
public class UtilizadorIntegrationTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private UtilizadorRepository utilizadorRepository;

  @Autowired private ViagemRepository viagemRepository;

  @BeforeEach
  void setUp() {
    viagemRepository.deleteAll();
    utilizadorRepository.deleteAll();
  }

  @Test
  void testRegistarCliente() throws Exception {
    mockMvc
        .perform(
            post("/api/utilizadores/clientes")
                .param("nome", "João Silva")
                .param("email", "joao_" + System.currentTimeMillis() + "@example.com")
                .param("subscricao", "OCASIONAL")
                .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").exists())
        .andExpect(jsonPath("$.nome").value("João Silva"))
        .andExpect(jsonPath("$.subscricao").value("OCASIONAL"));
  }

  @Test
  void testRegistarAdmin() throws Exception {
    mockMvc
        .perform(
            post("/api/utilizadores/admins")
                .param("nome", "Admin Teste")
                .param("email", "admin_" + System.currentTimeMillis() + "@example.com")
                .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").exists())
        .andExpect(jsonPath("$.nome").value("Admin Teste"));
  }

  @Test
  void testRegistarClienteComEmailDuplicado() throws Exception {
    String email = "duplicado_" + System.currentTimeMillis() + "@example.com";

    // Primeiro registo
    mockMvc
        .perform(
            post("/api/utilizadores/clientes")
                .param("nome", "Cliente 1")
                .param("email", email)
                .param("subscricao", "OCASIONAL")
                .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk());

    // Segundo registo com mesmo email
    mockMvc
        .perform(
            post("/api/utilizadores/clientes")
                .param("nome", "Cliente 2")
                .param("email", email)
                .param("subscricao", "ANUAL")
                .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", containsString("Já existe um utilizador com o email")));
  }

  @Test
  void testListarTodosUtilizadores() throws Exception {
    // Criar clientes e admins diretamente
    Cliente cliente1 =
        new Cliente(
            "Cliente 1",
            "cliente1_" + System.currentTimeMillis() + "@example.com",
            TipoSubscricao.OCASIONAL);
    Cliente cliente2 =
        new Cliente(
            "Cliente 2",
            "cliente2_" + System.currentTimeMillis() + "@example.com",
            TipoSubscricao.ANUAL);
    Admin admin1 = new Admin("Admin 1", "admin1_" + System.currentTimeMillis() + "@example.com");

    utilizadorRepository.saveAll(List.of(cliente1, cliente2, admin1));

    mockMvc
        .perform(get("/api/utilizadores"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(3)));
  }

  @Test
  void testListarClientes() throws Exception {
    Cliente cliente1 =
        new Cliente(
            "Cliente 1",
            "cliente1_" + System.currentTimeMillis() + "@example.com",
            TipoSubscricao.OCASIONAL);
    Cliente cliente2 =
        new Cliente(
            "Cliente 2",
            "cliente2_" + System.currentTimeMillis() + "@example.com",
            TipoSubscricao.ANUAL);
    Admin admin1 = new Admin("Admin 1", "admin1_" + System.currentTimeMillis() + "@example.com");

    utilizadorRepository.saveAll(List.of(cliente1, cliente2, admin1));

    mockMvc
        .perform(get("/api/utilizadores/clientes"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(2)))
        .andExpect(jsonPath("$[0].nome", anyOf(is("Cliente 1"), is("Cliente 2"))))
        .andExpect(jsonPath("$[1].nome", anyOf(is("Cliente 1"), is("Cliente 2"))));
  }

  @Test
  void testListarAdmins() throws Exception {
    Cliente cliente1 =
        new Cliente(
            "Cliente 1",
            "cliente1_" + System.currentTimeMillis() + "@example.com",
            TipoSubscricao.OCASIONAL);
    Admin admin1 = new Admin("Admin 1", "admin1_" + System.currentTimeMillis() + "@example.com");
    Admin admin2 = new Admin("Admin 2", "admin2_" + System.currentTimeMillis() + "@example.com");

    utilizadorRepository.saveAll(List.of(cliente1, admin1, admin2));

    mockMvc
        .perform(get("/api/utilizadores/admins"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(2)))
        .andExpect(jsonPath("$[0].nome", anyOf(is("Admin 1"), is("Admin 2"))))
        .andExpect(jsonPath("$[1].nome", anyOf(is("Admin 1"), is("Admin 2"))));
  }

  @Test
  void testGetClienteByIdComHistoricoViagens() throws Exception {
    Cliente cliente =
        new Cliente(
            "Cliente Teste",
            "cliente_" + System.currentTimeMillis() + "@example.com",
            TipoSubscricao.OCASIONAL);
    utilizadorRepository.save(cliente);

    // Criar algumas viagens para o cliente
    // Nota: Para criar viagens completas, precisamos de bicicletas e estações
    // Por agora, apenas verificamos que o endpoint funciona
    mockMvc
        .perform(get("/api/utilizadores/clientes/{id}", cliente.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(cliente.getId()))
        .andExpect(jsonPath("$.nome").value("Cliente Teste"))
        .andExpect(jsonPath("$.viagensIds").exists())
        .andExpect(jsonPath("$.viagensIds", hasSize(0)));
  }

  @Test
  void testGetAdminById() throws Exception {
    Admin admin = new Admin("Admin Teste", "admin_" + System.currentTimeMillis() + "@example.com");
    utilizadorRepository.save(admin);

    mockMvc
        .perform(get("/api/utilizadores/admins/{id}", admin.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(admin.getId()))
        .andExpect(jsonPath("$.nome").value("Admin Teste"))
        .andExpect(jsonPath("$.manutencoesIds").exists());
  }

  @Test
  void testGetClienteByIdNaoEncontrado() throws Exception {
    mockMvc
        .perform(get("/api/utilizadores/clientes/{id}", 999L))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message").exists());
  }

  @Test
  void testRegistarClienteComNomeVazio() throws Exception {
    mockMvc
        .perform(
            post("/api/utilizadores/clientes")
                .param("nome", "")
                .param("email", "teste_" + System.currentTimeMillis() + "@example.com")
                .param("subscricao", "OCASIONAL")
                .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", containsString("nome")));
  }

  @Test
  void testRegistarAdminComEmailVazio() throws Exception {
    mockMvc
        .perform(
            post("/api/utilizadores/admins")
                .param("nome", "Admin Teste")
                .param("email", "")
                .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", containsString("email")));
  }
}
