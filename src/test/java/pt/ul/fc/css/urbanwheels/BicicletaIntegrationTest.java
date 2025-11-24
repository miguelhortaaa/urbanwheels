package pt.ul.fc.css.urbanwheels;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;

import pt.ul.fc.css.urbanwheels.dto.BicicletaDto;
import pt.ul.fc.css.urbanwheels.entities.Bicicleta;
import pt.ul.fc.css.urbanwheels.entities.Estacao;
import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;
import pt.ul.fc.css.urbanwheels.repository.BicicletaRepository;
import pt.ul.fc.css.urbanwheels.repository.EstacaoRepository;

@SpringBootTest
@AutoConfigureMockMvc
public class BicicletaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BicicletaRepository bicicletaRepository;

    @Autowired
    private EstacaoRepository estacaoRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Estacao estacao;

    @BeforeEach
    void setUp() {
        bicicletaRepository.deleteAll();
        estacaoRepository.deleteAll();

        estacao = new Estacao();
        estacao.setNome("Estacao Central");
        estacao.setCapacidadeMaxima(2);
        estacaoRepository.save(estacao);
    }

    @Test
    void testCreateBicicleta() throws Exception {
        BicicletaDto dto = new BicicletaDto(null, "Modelo X", EstadoBicicleta.DISPONIVEL, estacao.getId(), List.of());

        mockMvc.perform(post("/api/bicicletas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.modelo").value("Modelo X"))
            .andExpect(jsonPath("$.estado").value("DISPONIVEL"))
            .andExpect(jsonPath("$.estacaoAssociadaId").value(estacao.getId()));
    }

    @Test
    void testGetAllBicicletas() throws Exception {
        bicicletaRepository.save(new Bicicleta("B1", EstadoBicicleta.DISPONIVEL, estacao, List.of()));
        bicicletaRepository.save(new Bicicleta("B2", EstadoBicicleta.DISPONIVEL, null, List.of()));

        mockMvc.perform(get("/api/bicicletas"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void testChangeEstado() throws Exception {
        Bicicleta bike = new Bicicleta("B1", EstadoBicicleta.DISPONIVEL, estacao, List.of());
        bicicletaRepository.save(bike);

        mockMvc.perform(patch("/api/bicicletas/{id}/estado?novoEstado={estado}", bike.getId(), "EM_MANUTENCAO"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estado").value("EM_MANUTENCAO"));
    }

    @Test
    void testMoveBicicletaToAnotherEstacao() throws Exception {
        Bicicleta bike = new Bicicleta("B1", EstadoBicicleta.DISPONIVEL, estacao, List.of());
        bicicletaRepository.save(bike);

        Estacao estacao2 = new Estacao();
        estacao2.setNome("Estacao 2");
        estacao2.setCapacidadeMaxima(2);
        estacaoRepository.save(estacao2);

        mockMvc.perform(patch("/api/bicicletas/{id}/mover?estacaoId={estacaoId}", bike.getId(), estacao2.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estacaoAssociadaId").value(estacao2.getId()));
    }

    @Test
    void testMoveBicicletaRemoveFromEstacao() throws Exception {
        Bicicleta bike = new Bicicleta("B1", EstadoBicicleta.DISPONIVEL, estacao, List.of());
        bicicletaRepository.save(bike);

        mockMvc.perform(patch("/api/bicicletas/{id}/mover", bike.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estacaoAssociadaId").doesNotExist());
    }

    @Test
    void testCreateBicicletaInvalidEstado() throws Exception {
        BicicletaDto dto = new BicicletaDto(null, "Modelo X", EstadoBicicleta.EM_USO, null, List.of());

        mockMvc.perform(post("/api/bicicletas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message", containsString("Não é possível criar uma bicicleta")));
    }

    @Test
    void testMoveBicicletaExceedingCapacity() throws Exception {
        bicicletaRepository.save(new Bicicleta("B1", EstadoBicicleta.DISPONIVEL, estacao, List.of()));
        bicicletaRepository.save(new Bicicleta("B2", EstadoBicicleta.DISPONIVEL, estacao, List.of()));

        Bicicleta bike = new Bicicleta("B3", EstadoBicicleta.DISPONIVEL, null, List.of());
        bicicletaRepository.save(bike);

        mockMvc.perform(patch("/api/bicicletas/{id}/mover?estacaoId={estacaoId}", bike.getId(), estacao.getId()))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message", containsString("Capacidade máxima")));
    }

    @Test
    void testGetBicicletasByEstado() throws Exception {
        bicicletaRepository.save(new Bicicleta("B1", EstadoBicicleta.DISPONIVEL, estacao, List.of()));
        bicicletaRepository.save(new Bicicleta("B2", EstadoBicicleta.EM_MANUTENCAO, estacao, List.of()));
        bicicletaRepository.save(new Bicicleta("B3", EstadoBicicleta.DISPONIVEL, null, List.of()));

        mockMvc.perform(get("/api/bicicletas")
                .param("estado", "DISPONIVEL"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[0].estado").value("DISPONIVEL"))
            .andExpect(jsonPath("$[1].estado").value("DISPONIVEL"));

        mockMvc.perform(get("/api/bicicletas")
                .param("estado", "EM_MANUTENCAO"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].estado").value("EM_MANUTENCAO"));
    }

}
