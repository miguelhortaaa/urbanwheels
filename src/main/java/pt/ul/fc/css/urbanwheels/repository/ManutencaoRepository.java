package pt.ul.fc.css.urbanwheels.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import pt.ul.fc.css.urbanwheels.entities.Manutencao;

public interface ManutencaoRepository extends JpaRepository<Manutencao, Long> {

    List<Manutencao> findByBicicletaIdAndDataFimIsNull(Long bicicletaId);

    Manutencao findTopByBicicletaIdOrderByDataInicioDesc(Long bicicletaId);

    /**
     * Retorna a bicicleta com mais manutenções no período especificado.
     * Como aproximação, conta o número de manutenções.
     */
    @Query("SELECT m.bicicleta.id, COUNT(m) " +
            "FROM Manutencao m " +
            "WHERE m.dataInicio >= :startDate " +
            "GROUP BY m.bicicleta.id " +
            "ORDER BY COUNT(m) DESC")
    List<Object[]> findBicicletaComMaisTempoManutencao(@Param("startDate") LocalDateTime startDate);

    /**
     * Retorna os administradores que registaram mais manutenções no período especificado.
     */
    @Query("SELECT m.admin.id, COUNT(m) " +
            "FROM Manutencao m " +
            "WHERE m.dataInicio >= :startDate AND m.admin IS NOT NULL " +
            "GROUP BY m.admin.id " +
            "ORDER BY COUNT(m) DESC")
    List<Object[]> findTopAdminsByManutencaoCount(@Param("startDate") LocalDateTime startDate);
}
