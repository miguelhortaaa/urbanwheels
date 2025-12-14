package pt.ul.fc.css.urbanwheels;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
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
import pt.ul.fc.css.urbanwheels.entities.Estacao;
import pt.ul.fc.css.urbanwheels.entities.Viagem;
import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;
import pt.ul.fc.css.urbanwheels.enums.TipoSubscricao;
import pt.ul.fc.css.urbanwheels.repository.BicicletaRepository;
import pt.ul.fc.css.urbanwheels.repository.EstacaoRepository;
import pt.ul.fc.css.urbanwheels.repository.ReservaRepository;
import pt.ul.fc.css.urbanwheels.repository.UtilizadorRepository;
import pt.ul.fc.css.urbanwheels.repository.ViagemRepository;

@SpringBootTest
@AutoConfigureMockMvc
public class ViagemIntegrationTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private ViagemRepository viagemRepository;

  @Autowired private ReservaRepository reservaRepository;

  @Autowired private BicicletaRepository bicicletaRepository;

  @Autowired private EstacaoRepository estacaoRepository;

  @Autowired private UtilizadorRepository utilizadorRepository;

  private Cliente cliente1;
  private Cliente cliente2;
  private Bicicleta bicicleta;
  private Estacao estacao1;
  private Estacao estacao2;

  @BeforeEach
  void setUp() {
    viagemRepository.deleteAll();
    reservaRepository.deleteAll();
    bicicletaRepository.deleteAll();
    estacaoRepository.deleteAll();
    utilizadorRepository.deleteAll();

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

    estacao1 = new Estacao();
    estacao1.setNome("Estação 1");
    estacao1.setCapacidadeMaxima(5);
    estacao1.setLatitude(40.0);
    estacao1.setLongitude(-8.0);
    estacaoRepository.save(estacao1);

    estacao2 = new Estacao();
    estacao2.setNome("Estação 2");
    estacao2.setCapacidadeMaxima(3);
    estacao2.setLatitude(41.0);
    estacao2.setLongitude(-7.0);
    estacaoRepository.save(estacao2);

    bicicleta = new Bicicleta("Modelo X", EstadoBicicleta.DISPONIVEL, estacao1, List.of());
    bicicletaRepository.save(bicicleta);
  }

  @Test
  void testLevantarBicicleta() throws Exception {
    reservarBicicleta(bicicleta.getId());

    mockMvc
        .perform(
            post("/api/viagens/levantar")
                .param("clienteId", cliente1.getId().toString())
                .param("bicicletaId", bicicleta.getId().toString())
                .param("estacaoId", estacao1.getId().toString())
                .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").exists())
        .andExpect(jsonPath("$.clienteId").value(cliente1.getId()))
        .andExpect(jsonPath("$.bicicletaId").value(bicicleta.getId()))
        .andExpect(jsonPath("$.estacaoOrigemId").value(estacao1.getId()))
        .andExpect(jsonPath("$.fimViagem").doesNotExist());
  }

  @Test
  void testEntregarBicicleta() throws Exception {
    reservarBicicleta(bicicleta.getId());

    // Primeiro levantar a bicicleta
    mockMvc
        .perform(
            post("/api/viagens/levantar")
                .param("clienteId", cliente1.getId().toString())
                .param("bicicletaId", bicicleta.getId().toString())
                .param("estacaoId", estacao1.getId().toString())
                .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk());

    // Depois entregar
    mockMvc
        .perform(
            post("/api/viagens/entregar")
                .param("clienteId", cliente1.getId().toString())
                .param("estacaoDestinoId", estacao2.getId().toString())
                .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.fimViagem").exists())
        .andExpect(jsonPath("$.estacaoDestinoId").value(estacao2.getId()));
  }

  @Test
  void testLevantarBicicletaEmManutencao() throws Exception {
    bicicleta.setEstado(EstadoBicicleta.EM_MANUTENCAO);
    bicicletaRepository.save(bicicleta);

    mockMvc
        .perform(
            post("/api/viagens/levantar")
                .param("clienteId", cliente1.getId().toString())
                .param("bicicletaId", bicicleta.getId().toString())
                .param("estacaoId", estacao1.getId().toString())
                .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", containsString("não está reservada")));
  }

  @Test
  void testLevantarBicicletaEmUso() throws Exception {
    bicicleta.setEstado(EstadoBicicleta.EM_USO);
    bicicletaRepository.save(bicicleta);

    mockMvc
        .perform(
            post("/api/viagens/levantar")
                .param("clienteId", cliente1.getId().toString())
                .param("bicicletaId", bicicleta.getId().toString())
                .param("estacaoId", estacao1.getId().toString())
                .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", containsString("não está reservada")));
  }

  @Test
  void testLevantarBicicletaQuandoClienteTemViagemEmCurso() throws Exception {
    reservarBicicleta(bicicleta.getId());

    // Criar uma viagem em curso para o cliente
    Viagem viagemEmCurso = new Viagem(LocalDateTime.now(), cliente1, bicicleta, estacao1);
    viagemRepository.save(viagemEmCurso);

    // Criar outra bicicleta disponível
    Bicicleta outraBicicleta =
        new Bicicleta("Modelo Y", EstadoBicicleta.DISPONIVEL, estacao1, List.of());
    bicicletaRepository.save(outraBicicleta);

    mockMvc
        .perform(
            post("/api/viagens/levantar")
                .param("clienteId", cliente1.getId().toString())
                .param("bicicletaId", outraBicicleta.getId().toString())
                .param("estacaoId", estacao1.getId().toString())
                .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", containsString("já tem uma viagem em curso")));
  }

  @Test
  void testEntregarBicicletaEmEstacaoCheia() throws Exception {
    // Encher a estação 2 até a capacidade máxima
    for (int i = 0; i < estacao2.getCapacidadeMaxima(); i++) {
      Bicicleta bike = new Bicicleta("Bike " + i, EstadoBicicleta.DISPONIVEL, estacao2, List.of());
      bicicletaRepository.save(bike);
    }

    reservarBicicleta(bicicleta.getId());

    // Levantar uma bicicleta
    mockMvc
        .perform(
            post("/api/viagens/levantar")
                .param("clienteId", cliente1.getId().toString())
                .param("bicicletaId", bicicleta.getId().toString())
                .param("estacaoId", estacao1.getId().toString())
                .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk());

    // Tentar entregar na estação cheia
    mockMvc
        .perform(
            post("/api/viagens/entregar")
                .param("clienteId", cliente1.getId().toString())
                .param("estacaoDestinoId", estacao2.getId().toString())
                .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", containsString("Capacidade máxima atingida")));
  }

  @Test
  void testEntregarBicicletaSemViagemEmCurso() throws Exception {
    mockMvc
        .perform(
            post("/api/viagens/entregar")
                .param("clienteId", cliente1.getId().toString())
                .param("estacaoDestinoId", estacao2.getId().toString())
                .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", containsString("não tem nenhuma viagem em curso")));
  }

  @Test
  void testListarViagens() throws Exception {
    // Criar algumas viagens
    Viagem viagem1 = new Viagem(LocalDateTime.now().minusHours(2), cliente1, bicicleta, estacao1);
    viagem1.setFimViagem(LocalDateTime.now().minusHours(1));
    viagem1.setEstacaoDestino(estacao2);
    viagemRepository.save(viagem1);

    mockMvc
        .perform(get("/api/viagens"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(1)));
  }

  @Test
  void testListarViagensPorCliente() throws Exception {
    Viagem viagem1 = new Viagem(LocalDateTime.now().minusHours(2), cliente1, bicicleta, estacao1);
    viagem1.setFimViagem(LocalDateTime.now().minusHours(1));
    viagem1.setEstacaoDestino(estacao2);
    viagemRepository.save(viagem1);

    mockMvc
        .perform(get("/api/viagens/cliente/{clienteId}", cliente1.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].clienteId").value(cliente1.getId()));
  }

  @Test
  void testListarViagensPorEstacoes() throws Exception {
    Viagem viagem1 = new Viagem(LocalDateTime.now().minusHours(2), cliente1, bicicleta, estacao1);
    viagem1.setFimViagem(LocalDateTime.now().minusHours(1));
    viagem1.setEstacaoDestino(estacao2);
    viagemRepository.save(viagem1);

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
  void testDoisUtilizadoresTentamLevantarMesmaBicicletaSimultaneamente() throws Exception {

    int numThreads = 5;
    ExecutorService executor = Executors.newFixedThreadPool(numThreads);
    CountDownLatch latch = new CountDownLatch(numThreads);
    AtomicInteger sucessos = new AtomicInteger(0);
    AtomicInteger falhas = new AtomicInteger(0);

    // Criar clientes antes de iniciar as threads
    Cliente[] clientes = new Cliente[numThreads];
    for (int i = 0; i < numThreads; i++) {
      clientes[i] =
          new Cliente(
              "Cliente " + i,
              "cliente_" + i + "_" + System.currentTimeMillis() + "@example.com",
              TipoSubscricao.OCASIONAL);
    }
    utilizadorRepository.saveAll(List.of(clientes));

    for (int i = 0; i < numThreads; i++) {
      final int threadId = i;
      executor.submit(
          () -> {
            try {
              latch.countDown();
              latch.await(); // Esperar que todas as threads estejam prontas

              int reservaStatus =
                  mockMvc
                      .perform(
                          post("/api/viagens/reservar")
                              .param("clienteId", clientes[threadId].getId().toString())
                              .param("bicicletaId", bicicleta.getId().toString())
                              .param("estacaoId", estacao1.getId().toString())
                              .contentType(MediaType.APPLICATION_JSON))
                      .andReturn()
                      .getResponse()
                      .getStatus();

              if (reservaStatus == 200) {
                  // If reservation succeeded, try to lift the bike
                  int levantarStatus =
                      mockMvc
                          .perform(
                              post("/api/viagens/levantar")
                                  .param("clienteId", clientes[threadId].getId().toString())
                                  .param("bicicletaId", bicicleta.getId().toString())
                                  .param("estacaoId", estacao1.getId().toString())
                                  .contentType(MediaType.APPLICATION_JSON))
                          .andReturn()
                          .getResponse()
                          .getStatus();

                  if (levantarStatus == 200) {
                      sucessos.incrementAndGet();
                  } else {
                      falhas.incrementAndGet();
                  }
              } else {
                  falhas.incrementAndGet();
              }
          } catch (Exception e) {
              falhas.incrementAndGet();
          }
      });
    }

    executor.shutdown();
    while (!executor.isTerminated()) {
      Thread.sleep(100);
    }

    // Com lock pessimista, apenas UMA thread deve ter sucesso
    // As outras devem falhar porque a bicicleta já foi levantada
    org.junit.jupiter.api.Assertions.assertEquals(
        1, sucessos.get(), "Apenas uma requisição deve ter sucesso");
    org.junit.jupiter.api.Assertions.assertEquals(
        numThreads - 1, falhas.get(), "As outras requisições devem falhar");
  }

  @Test
  void testAdminNaoPodeIniciarManutencaoDeBicicletaEmUso() throws Exception {
    Admin admin = new Admin("Admin Teste", "admin_" + System.currentTimeMillis() + "@example.com");
    utilizadorRepository.save(admin);

    reservarBicicleta(bicicleta.getId());

    // Cliente levanta a bicicleta
    mockMvc
        .perform(
            post("/api/viagens/levantar")
                .param("clienteId", cliente1.getId().toString())
                .param("bicicletaId", bicicleta.getId().toString())
                .param("estacaoId", estacao1.getId().toString())
                .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk());

    // Admin tenta iniciar manutenção da bicicleta em uso
    mockMvc
        .perform(
            post("/api/manutencoes/iniciar")
                .param("adminId", admin.getId().toString())
                .param("bicicletaId", bicicleta.getId().toString())
                .param("descricao", "Revisão")
                .param("custo", "50.0")
                .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message", containsString("deve estar DISPONIVEL")));
  }

  // Para ser mais facil de reservar bicicletas
  private void reservarBicicleta(Long bicicletaId) throws Exception {
      mockMvc.perform(
          post("/api/viagens/reservar")
              .param("clienteId", cliente1.getId().toString())
              .param("bicicletaId", bicicletaId.toString())
              .param("estacaoId", estacao1.getId().toString())
              .contentType(MediaType.APPLICATION_JSON))
          .andExpect(status().isOk());
  }
}
