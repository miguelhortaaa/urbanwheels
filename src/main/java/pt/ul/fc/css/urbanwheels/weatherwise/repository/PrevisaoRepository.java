package pt.ul.fc.css.urbanwheels.weatherwise.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.urbanwheels.weatherwise.entities.Previsao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PrevisaoRepository extends JpaRepository<Previsao, Long> {
    Optional<Previsao> findByLocalidadeIdAndDataDia(Long localidadeId, LocalDate dataDia);
    
    @Query("SELECT p FROM Previsao p WHERE p.localidade.id = :localidadeId ORDER BY p.dataDia DESC")
    List<Previsao> findByLocalidadeIdOrderByDataDiaDesc(@Param("localidadeId") Long localidadeId);
}

