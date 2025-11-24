package pt.ul.fc.css.urbanwheels;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import pt.ul.fc.css.urbanwheels.entities.Admin;
import pt.ul.fc.css.urbanwheels.entities.Bicicleta;
import pt.ul.fc.css.urbanwheels.entities.Cliente;
import pt.ul.fc.css.urbanwheels.entities.Estacao;
import pt.ul.fc.css.urbanwheels.entities.Manutencao;
import pt.ul.fc.css.urbanwheels.entities.Viagem;
import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;
import pt.ul.fc.css.urbanwheels.enums.TipoSubscricao;
import pt.ul.fc.css.urbanwheels.repository.BicicletaRepository;
import pt.ul.fc.css.urbanwheels.repository.EstacaoRepository;
import pt.ul.fc.css.urbanwheels.repository.ManutencaoRepository;
import pt.ul.fc.css.urbanwheels.repository.UtilizadorRepository;
import pt.ul.fc.css.urbanwheels.repository.ViagemRepository;

@SpringBootTest
@AutoConfigureMockMvc
public class RelatorioIntegrationTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private EstacaoRepository estacaoRepository;

  @Autowired private BicicletaRepository bicicletaRepository;

  @Autowired private ViagemRepository viagemRepository;

  @Autowired private ManutencaoRepository manutencaoRepository;

  @Autowired private UtilizadorRepository utilizadorRepository;

  private Estacao estacao1;
  private Estacao estacao2;
  private Estacao estacao3;
  private Cliente cliente1;
  private Cliente cliente2;
  private Admin admin1;
  private Admin admin2;

  @BeforeEach
  void setUp() {
    manutencaoRepository.deleteAll();
    viagemRepository.deleteAll();
    bicicletaRepository.deleteAll();
    estacaoRepository.deleteAll();
    utilizadorRepository.deleteAll();

    estacao1 = new Estacao();
    estacao1.setNome("Estação Central");
    estacao1.setCapacidadeMaxima(10);
    estacao1.setLatitude(40.0);
    estacao1.setLongitude(-8.0);
    estacaoRepository.save(estacao1);

    estacao2 = new Estacao();
    estacao2.setNome("Estação Norte");
    estacao2.setCapacidadeMaxima(5);
    estacao2.setLatitude(41.0);
    estacao2.setLongitude(-7.0);
    estacaoRepository.save(estacao2);

    estacao3 = new Estacao();
    estacao3.setNome("Estação Sul");
    estacao3.setCapacidadeMaxima(8);
    estacao3.setLatitude(39.0);
    estacao3.setLongitude(-9.0);
    estacaoRepository.save(estacao3);

    cliente1 =
        new Cliente(
            "Cliente 1",
            "cliente1_" + System.currentTimeMillis() + "@example.com",
            TipoSubscricao.OCASIONAL);
    cliente2 =
        new Cliente(
            "Cliente 2",
            "cliente2_" + System.currentTimeMillis() + "@example.com",
            TipoSubscricao.ANUAL);
    utilizadorRepository.saveAll(List.of(cliente1, cliente2));

    admin1 = new Admin("Admin 1", "admin1_" + System.currentTimeMillis() + "@example.com");
    admin2 = new Admin("Admin 2", "admin2_" + System.currentTimeMillis() + "@example.com");
    utilizadorRepository.saveAll(List.of(admin1, admin2));
  }

  @Test
  void testGetEstacoesComMaisBicicletasDisponiveis() throws Exception {
    // Criar bicicletas disponíveis em diferentes estações
    Bicicleta b1 = new Bicicleta("B1", EstadoBicicleta.DISPONIVEL, estacao1, List.of());
    Bicicleta b2 = new Bicicleta("B2", EstadoBicicleta.DISPONIVEL, estacao1, List.of());
    Bicicleta b3 = new Bicicleta("B3", EstadoBicicleta.DISPONIVEL, estacao1, List.of());
    Bicicleta b4 = new Bicicleta("B4", EstadoBicicleta.DISPONIVEL, estacao2, List.of());
    Bicicleta b5 =
        new Bicicleta("B5", EstadoBicicleta.EM_USO, estacao2, List.of()); // Não disponível
    bicicletaRepository.saveAll(List.of(b1, b2, b3, b4, b5));

    mockMvc
        .perform(get("/api/relatorios/estacoes/mais-bicicletas-disponiveis"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))))
        .andExpect(jsonPath("$[0].nome", anyOf(is("Estação Central"), is("Estação Norte"))))
        .andExpect(jsonPath("$[0].bicicletasIds", hasSize(greaterThanOrEqualTo(1))));
  }

  @Test
  void testGetClientesComMaisViagensUltimoMes() throws Exception {
    // Criar bicicletas
    Bicicleta b1 = new Bicicleta("B1", EstadoBicicleta.DISPONIVEL, estacao1, List.of());
    Bicicleta b2 = new Bicicleta("B2", EstadoBicicleta.DISPONIVEL, estacao1, List.of());
    bicicletaRepository.saveAll(List.of(b1, b2));

    // Criar viagens no último mês
    LocalDateTime agora = LocalDateTime.now();
    Viagem v1 = new Viagem(agora.minusDays(10), cliente1, b1, estacao1);
    v1.setFimViagem(agora.minusDays(10).plusHours(1));
    v1.setEstacaoDestino(estacao2);
    viagemRepository.save(v1);

    Viagem v2 = new Viagem(agora.minusDays(5), cliente1, b1, estacao1);
    v2.setFimViagem(agora.minusDays(5).plusHours(1));
    v2.setEstacaoDestino(estacao2);
    viagemRepository.save(v2);

    Viagem v3 = new Viagem(agora.minusDays(3), cliente2, b2, estacao1);
    v3.setFimViagem(agora.minusDays(3).plusHours(1));
    v3.setEstacaoDestino(estacao2);
    viagemRepository.save(v3);

    mockMvc
        .perform(get("/api/relatorios/clientes/mais-viagens-ultimo-mes"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
        .andExpect(jsonPath("$[0].clienteId").exists())
        .andExpect(jsonPath("$[0].numeroViagens").exists());
  }

  @Test
  void testGetEstacaoMaisUtilizadaPorCliente() throws Exception {
    Bicicleta b1 = new Bicicleta("B1", EstadoBicicleta.DISPONIVEL, estacao1, List.of());
    bicicletaRepository.save(b1);

    // Cliente 1 usa estação1 mais vezes
    LocalDateTime agora = LocalDateTime.now();
    for (int i = 0; i < 3; i++) {
      Viagem v = new Viagem(agora.minusDays(i), cliente1, b1, estacao1);
      v.setFimViagem(agora.minusDays(i).plusHours(1));
      v.setEstacaoDestino(estacao2);
      viagemRepository.save(v);
    }

    mockMvc
        .perform(
            get("/api/relatorios/clientes/{clienteId}/estacao-mais-utilizada", cliente1.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.estacaoId").exists())
        .andExpect(jsonPath("$.numeroUtilizacoes").exists());
  }

  @Test
  void testGetBicicletaComMaisTempoManutencaoUltimoAno() throws Exception {
    Bicicleta b1 = new Bicicleta("B1", EstadoBicicleta.DISPONIVEL, null, List.of());
    Bicicleta b2 = new Bicicleta("B2", EstadoBicicleta.DISPONIVEL, null, List.of());
    bicicletaRepository.saveAll(List.of(b1, b2));

    // Criar manutenções finalizadas no último ano
    LocalDateTime agora = LocalDateTime.now();
    Manutencao m1 =
        new Manutencao(
            agora.minusMonths(6), agora.minusMonths(6).plusDays(5), "Revisão 1", 50.0, b1, admin1);
    Manutencao m2 =
        new Manutencao(
            agora.minusMonths(3), agora.minusMonths(3).plusDays(10), "Revisão 2", 75.0, b1, admin1);
    Manutencao m3 =
        new Manutencao(
            agora.minusMonths(2), agora.minusMonths(2).plusDays(2), "Revisão 3", 30.0, b2, admin2);
    manutencaoRepository.saveAll(List.of(m1, m2, m3));

    mockMvc
        .perform(get("/api/relatorios/bicicletas/mais-tempo-manutencao-ultimo-ano"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.bicicletaId").exists())
        .andExpect(jsonPath("$.tempoTotalSegundos").exists())
        .andExpect(jsonPath("$.tempoTotalHoras").exists());
  }

  @Test
  void testGetAdminsComMaisManutencoes() throws Exception {
    Bicicleta b1 = new Bicicleta("B1", EstadoBicicleta.DISPONIVEL, null, List.of());
    Bicicleta b2 = new Bicicleta("B2", EstadoBicicleta.DISPONIVEL, null, List.of());
    bicicletaRepository.saveAll(List.of(b1, b2));

    // Criar manutenções no último mês
    LocalDateTime agora = LocalDateTime.now();
    Manutencao m1 =
        new Manutencao(agora.minusDays(10), agora.minusDays(9), "Revisão 1", 50.0, b1, admin1);
    Manutencao m2 =
        new Manutencao(agora.minusDays(5), agora.minusDays(4), "Revisão 2", 60.0, b2, admin1);
    Manutencao m3 =
        new Manutencao(agora.minusDays(3), agora.minusDays(2), "Revisão 3", 40.0, b1, admin2);
    manutencaoRepository.saveAll(List.of(m1, m2, m3));

    mockMvc
        .perform(get("/api/relatorios/admins/mais-manutencoes"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
        .andExpect(jsonPath("$[0].adminId").exists())
        .andExpect(jsonPath("$[0].numeroManutencoes").exists());
  }

  @Test
  void testListarViagensEntreEstacoes() throws Exception {
    Bicicleta b1 = new Bicicleta("B1", EstadoBicicleta.DISPONIVEL, estacao1, List.of());
    bicicletaRepository.save(b1);

    LocalDateTime agora = LocalDateTime.now();
    Viagem v1 = new Viagem(agora.minusDays(1), cliente1, b1, estacao1);
    v1.setFimViagem(agora.minusDays(1).plusHours(1));
    v1.setEstacaoDestino(estacao2);
    viagemRepository.save(v1);

    Viagem v2 = new Viagem(agora.minusDays(2), cliente2, b1, estacao1);
    v2.setFimViagem(agora.minusDays(2).plusHours(1));
    v2.setEstacaoDestino(estacao3);
    viagemRepository.save(v2);

    // Testar endpoint de viagens entre estações (já existe no ViagemController)
    mockMvc
        .perform(
            get("/api/viagens/estacoes")
                .param("origemId", estacao1.getId().toString())
                .param("destinoId", estacao2.getId().toString()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].estacaoOrigemId").value(estacao1.getId()))
        .andExpect(jsonPath("$[0].estacaoDestinoId").value(estacao2.getId()));
  }

  @Test
  void testGetEstacoesComMaisBicicletasDisponiveisOrdenacao() throws Exception {
    // Estação 1: 3 bicicletas disponíveis
    Bicicleta b1 = new Bicicleta("B1", EstadoBicicleta.DISPONIVEL, estacao1, List.of());
    Bicicleta b2 = new Bicicleta("B2", EstadoBicicleta.DISPONIVEL, estacao1, List.of());
    Bicicleta b3 = new Bicicleta("B3", EstadoBicicleta.DISPONIVEL, estacao1, List.of());

    // Estação 2: 1 bicicleta disponível
    Bicicleta b4 = new Bicicleta("B4", EstadoBicicleta.DISPONIVEL, estacao2, List.of());

    // Estação 3: 2 bicicletas disponíveis
    Bicicleta b5 = new Bicicleta("B5", EstadoBicicleta.DISPONIVEL, estacao3, List.of());
    Bicicleta b6 = new Bicicleta("B6", EstadoBicicleta.DISPONIVEL, estacao3, List.of());

    bicicletaRepository.saveAll(List.of(b1, b2, b3, b4, b5, b6));

    mockMvc
        .perform(get("/api/relatorios/estacoes/mais-bicicletas-disponiveis"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(3)))
        // Estação 1 deve estar primeiro (3 bicicletas)
        .andExpect(jsonPath("$[0].nome").value("Estação Central"));
  }
}
