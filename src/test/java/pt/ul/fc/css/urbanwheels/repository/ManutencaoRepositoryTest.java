package pt.ul.fc.css.urbanwheels.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import pt.ul.fc.css.urbanwheels.entities.Admin;
import pt.ul.fc.css.urbanwheels.entities.Bicicleta;
import pt.ul.fc.css.urbanwheels.entities.Manutencao;
import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;


@DataJpaTest
public class ManutencaoRepositoryTest {

    @Autowired
    private ManutencaoRepository manutencaoRepository;

    @Autowired
    private BicicletaRepository bicicletaRepository;

    @Autowired
    private AdminRepository adminRepository;

    private Bicicleta bike1, bike2;
    private Admin admin1, admin2;

    @BeforeEach
    void setup() {
        manutencaoRepository.deleteAll();
        bicicletaRepository.deleteAll();
        adminRepository.deleteAll();

        admin1 = new Admin("Admin1", "admin1_" + System.currentTimeMillis() + "@example.com");
        admin2 = new Admin("Admin2", "admin2_" + System.currentTimeMillis() + "@example.com");
        adminRepository.saveAll(List.of(admin1, admin2));

        bike1 = new Bicicleta("Modelo1", EstadoBicicleta.DISPONIVEL, null, List.of());
        bike2 = new Bicicleta("Modelo2", EstadoBicicleta.DISPONIVEL, null, List.of());
        bicicletaRepository.saveAll(List.of(bike1, bike2));

        manutencaoRepository.save(new Manutencao(LocalDateTime.now().minusDays(2),
                                                 LocalDateTime.now().minusDays(1),
                                                 "Revisão 1", 20.0, bike1, admin1));
        manutencaoRepository.save(new Manutencao(LocalDateTime.now().minusDays(3),
                                                 LocalDateTime.now().minusDays(2),
                                                 "Revisão 2", 25.0, bike1, admin2));
        manutencaoRepository.save(new Manutencao(LocalDateTime.now().minusDays(1),
                                                 null,
                                                 "Revisão 3", 30.0, bike2, admin1));
    }

    @Test
    void testFindBicicletaComMaisTempoManutencao() {
        List<Object[]> result = manutencaoRepository.findBicicletaComMaisTempoManutencao(LocalDateTime.now().minusDays(5));

        assertThat(result.get(0)[0]).isEqualTo(bike1.getId());
        assertThat((Long) result.get(0)[1]).isEqualTo(2L);
    }

    @Test
    void testFindTopAdminsByManutencaoCount() {
        List<Object[]> result = manutencaoRepository.findTopAdminsByManutencaoCount(LocalDateTime.now().minusDays(5));

        assertThat(result.get(0)[0]).isEqualTo(admin1.getId());
        assertThat((Long) result.get(0)[1]).isEqualTo(2L);

        assertThat(result.get(1)[0]).isEqualTo(admin2.getId());
        assertThat((Long) result.get(1)[1]).isEqualTo(1L);
    }
}
