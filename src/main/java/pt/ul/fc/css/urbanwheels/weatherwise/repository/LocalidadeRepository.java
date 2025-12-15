package pt.ul.fc.css.urbanwheels.weatherwise.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.urbanwheels.weatherwise.entities.Localidade;

import java.util.Optional;

@Repository
public interface LocalidadeRepository extends JpaRepository<Localidade, Long> {
    Optional<Localidade> findByNome(String nome);
    
    // Busca exata (para compatibilidade)
    Optional<Localidade> findByLatitudeAndLongitude(Double latitude, Double longitude);
    
    // Busca com tolerância para coordenadas (útil quando há diferenças de precisão)
    @Query("SELECT l FROM Localidade l WHERE ABS(l.latitude - :latitude) < 0.0001 AND ABS(l.longitude - :longitude) < 0.0001")
    Optional<Localidade> findByLatitudeAndLongitudeWithTolerance(@Param("latitude") Double latitude, @Param("longitude") Double longitude);
}

