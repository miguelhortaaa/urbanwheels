package pt.ul.fc.css.urbanwheels.weatherwise.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.urbanwheels.weatherwise.entities.Consulta;

import java.util.List;

@Repository
public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    List<Consulta> findByLocalidadeIdOrderByDataHoraDesc(Long localidadeId);
    
    @Query("SELECT COUNT(c) FROM Consulta c WHERE c.localidade.id = :localidadeId")
    long countByLocalidadeId(@Param("localidadeId") Long localidadeId);
    
    @Query("SELECT c.autor, COUNT(c) as total FROM Consulta c WHERE c.localidade.id = :localidadeId GROUP BY c.autor ORDER BY total DESC")
    List<Object[]> findTopUserByLocalidadeId(@Param("localidadeId") Long localidadeId);
}

