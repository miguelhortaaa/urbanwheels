package pt.ul.fc.css.urbanwheels.repository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import pt.ul.fc.css.urbanwheels.entities.Estacao;

@DataJpaTest
public class EstacaoRepositoryTest {

    @Autowired
    private EstacaoRepository estacaoRepository;

    private Estacao estacao1;

    @BeforeEach
    void setup() {
        estacaoRepository.deleteAll();

        estacao1 = new Estacao("EstacaoA", 40.0, -8.0, 10, null);
        estacaoRepository.save(estacao1);
    }

    @Test
    void testFindByNome() {
        Optional<Estacao> result = estacaoRepository.findByNome("EstacaoA");
        assertThat(result).isPresent();
        assertThat(result.get().getNome()).isEqualTo("EstacaoA");
    }

    @Test
    void testSaveAndFind() {
        Estacao estacao2 = new Estacao("EstacaoB", 41.0, -7.0, 15, null);
        estacaoRepository.save(estacao2);

        Optional<Estacao> found = estacaoRepository.findById(estacao2.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getNome()).isEqualTo("EstacaoB");
    }
}