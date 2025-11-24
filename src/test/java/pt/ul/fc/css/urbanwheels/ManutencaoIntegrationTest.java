package pt.ul.fc.css.urbanwheels;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import pt.ul.fc.css.urbanwheels.entities.Bicicleta;
import pt.ul.fc.css.urbanwheels.entities.Cliente;
import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;
import pt.ul.fc.css.urbanwheels.enums.TipoSubscricao;
import pt.ul.fc.css.urbanwheels.repository.BicicletaRepository;
import pt.ul.fc.css.urbanwheels.repository.UtilizadorRepository;

@SpringBootTest
@AutoConfigureMockMvc
public class ManutencaoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BicicletaRepository bicicletaRepository;

    @Autowired
    private UtilizadorRepository utilizadorRepository;

    private Bicicleta bike;
    private Admin admin;

    @BeforeEach
    void setup() {
        bicicletaRepository.deleteAll();
        utilizadorRepository.deleteAll();

        admin = new Admin("Admin1", "admin_" + System.currentTimeMillis() + "@example.com");
        utilizadorRepository.save(admin);

        bike = new Bicicleta("ModeloX", EstadoBicicleta.DISPONIVEL, null, List.of());
        bicicletaRepository.save(bike);
    }

    @Test
    void testIniciarManutencaoSucesso() throws Exception {
        mockMvc.perform(post("/api/manutencoes/iniciar")
                        .param("adminId", admin.getId().toString())
                        .param("bicicletaId", bike.getId().toString())
                        .param("descricao", "Revisão geral")
                        .param("custo", "50.0")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descricao").value("Revisão geral"))
                .andExpect(jsonPath("$.bicicletaId").value(bike.getId()));
    }

    @Test
    void testIniciarManutencaoBicicletaNaoDisponivel() throws Exception {
        bike.setEstado(EstadoBicicleta.EM_USO);
        bicicletaRepository.save(bike);

        mockMvc.perform(post("/api/manutencoes/iniciar")
                        .param("adminId", admin.getId().toString())
                        .param("bicicletaId", bike.getId().toString())
                        .param("descricao", "Revisão")
                        .param("custo", "50.0")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Não é possível iniciar manutenção na bicicleta " + bike.getId() + ". A bicicleta deve estar DISPONIVEL, mas está EM_USO."));
    }

    @Test
    void testIniciarManutencaoComUsuarioNaoAdmin() throws Exception {
        Cliente cliente = new Cliente("Cliente1",
                                      "cliente_" + System.currentTimeMillis() + "@example.com",
                                      TipoSubscricao.OCASIONAL);
        utilizadorRepository.save(cliente);

        mockMvc.perform(post("/api/manutencoes/iniciar")
                        .param("adminId", cliente.getId().toString())
                        .param("bicicletaId", bike.getId().toString())
                        .param("descricao", "Teste")
                        .param("custo", "30.0")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("O utilizador com id " + cliente.getId() + " não é um administrador. Apenas administradores podem registar manutenções."));
    }

    @Test
    void testFinalizarManutencaoSucesso() throws Exception {
        mockMvc.perform(post("/api/manutencoes/iniciar")
                        .param("adminId", admin.getId().toString())
                        .param("bicicletaId", bike.getId().toString())
                        .param("descricao", "Revisão")
                        .param("custo", "50.0")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/manutencoes/finalizar")
                        .param("adminId", admin.getId().toString())
                        .param("bicicletaId", bike.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bicicletaId").value(bike.getId()));
    }

    @Test
    void testFinalizarManutencaoSemManutencaoEmCurso() throws Exception {
        mockMvc.perform(post("/api/manutencoes/finalizar")
                        .param("adminId", admin.getId().toString())
                        .param("bicicletaId", bike.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("A bicicleta " + bike.getId() + " não possui manutenção em curso."));
    }

    @Test
    void testNaoPermitirDuplaManutencao() throws Exception {
        mockMvc.perform(post("/api/manutencoes/iniciar")
                        .param("adminId", admin.getId().toString())
                        .param("bicicletaId", bike.getId().toString())
                        .param("descricao", "Primeira manutenção")
                        .param("custo", "50.0")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/manutencoes/iniciar")
                        .param("adminId", admin.getId().toString())
                        .param("bicicletaId", bike.getId().toString())
                        .param("descricao", "Segunda manutenção")
                        .param("custo", "30.0")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Não é possível iniciar manutenção na bicicleta " + bike.getId() + ". A bicicleta deve estar DISPONIVEL, mas está EM_MANUTENCAO."));
    }

    @Test
    void testFinalizarManutencaoComBikeDisponivel() throws Exception {
        mockMvc.perform(post("/api/manutencoes/finalizar")
                        .param("adminId", admin.getId().toString())
                        .param("bicicletaId", bike.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("A bicicleta " + bike.getId() + " não possui manutenção em curso."));
    }
}
