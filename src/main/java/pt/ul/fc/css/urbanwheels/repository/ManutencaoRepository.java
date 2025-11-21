package pt.ul.fc.css.urbanwheels.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.ul.fc.css.urbanwheels.entities.Manutencao;

public interface ManutencaoRepository extends JpaRepository<Manutencao, Long> {

    List<Manutencao> findByBicicletaIdAndDataFimIsNull(Long bicicletaId);

    Manutencao findTopByBicicletaIdOrderByDataInicioDesc(Long bicicletaId);

}
