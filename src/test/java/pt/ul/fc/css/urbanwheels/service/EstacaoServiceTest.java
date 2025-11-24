package pt.ul.fc.css.urbanwheels.service;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import pt.ul.fc.css.urbanwheels.dto.EstacaoDto;
import pt.ul.fc.css.urbanwheels.exceptions.BusinessRuleException;
import pt.ul.fc.css.urbanwheels.exceptions.EstacaoNotFoundException;
import pt.ul.fc.css.urbanwheels.services.EstacaoService;

@SpringBootTest
@Transactional
public class EstacaoServiceTest {

    @Autowired
    private EstacaoService estacaoService;

    private EstacaoDto estacaoDto;

    @BeforeEach
    void setup() {
        estacaoDto = new EstacaoDto(null, "Central_" + System.nanoTime(), 40.1, -8.1, 12, null);
    }

    @Test
    void testCreateEstacaoSuccess() {
        EstacaoDto saved = estacaoService.createEstacao(estacaoDto);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getNome()).isEqualTo(estacaoDto.getNome());
        assertThat(saved.getLatitude()).isEqualTo(estacaoDto.getLatitude());
        assertThat(saved.getLongitude()).isEqualTo(estacaoDto.getLongitude());
        assertThat(saved.getCapacidadeMaxima()).isEqualTo(estacaoDto.getCapacidadeMaxima());
    }

    @Test
    void testCreateEstacaoWithoutName() {
        estacaoDto.setNome(null);

        assertThrows(BusinessRuleException.class, () -> estacaoService.createEstacao(estacaoDto));
    }

    @Test
    void testCreateEstacaoWithZeroCapacity() {
        estacaoDto.setCapacidadeMaxima(0);

        assertThrows(BusinessRuleException.class, () -> estacaoService.createEstacao(estacaoDto));
    }

    @Test
    void testGetAllEstacoes() {
        estacaoService.createEstacao(estacaoDto);

        List<EstacaoDto> estacoes = estacaoService.getAllEstacoes();
        assertThat(estacoes).isNotEmpty();
        assertThat(estacoes).anyMatch(e -> e.getNome().equals(estacaoDto.getNome()));
    }

    @Test
    void testGetEstacaoByIdSuccess() {
        EstacaoDto saved = estacaoService.createEstacao(estacaoDto);

        EstacaoDto found = estacaoService.getEstacaoById(saved.getId());
        assertThat(found.getNome()).isEqualTo(saved.getNome());
    }

    @Test
    void testGetEstacaoByIdNotFound() {
        assertThrows(EstacaoNotFoundException.class, () -> estacaoService.getEstacaoById(9999L));
    }

    @Test
    void testCreateDuplicateNameThrows() {
        EstacaoDto first = estacaoService.createEstacao(estacaoDto);

        EstacaoDto duplicate = new EstacaoDto(null, first.getNome(), 40.2, -8.2, 15, null);
        assertThrows(BusinessRuleException.class, () -> estacaoService.createEstacao(duplicate));
    }
}