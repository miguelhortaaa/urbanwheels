package pt.ul.fc.css.urbanwheels.repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.urbanwheels.entities.Bicicleta;
import pt.ul.fc.css.urbanwheels.entities.Estacao;
import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;

/**
 * Repositório JPA que trata do acesso à base de dados da entidade Bicicleta. Fornece operações CRUD
 * automáticas e permite definir queries específicas.
 */
@Repository
public interface BicicletaRepository extends JpaRepository<Bicicleta, Long> {

  /**
   * Retorna todas as bicicletas que estão numa estação específica.
   *
   * @param estacao A estação para filtrar as bicicletas.
   * @return Lista de bicicletas presentes na estação.
   */
  List<Bicicleta> findByEstacaoAssociada(Estacao estacao);

  /**
   * Retorna todas as bicicletas que tenham um estado específica.
   *
   * @param estado O estado para filtrar as bicicletas.
   * @return Lista de bicicletas com o estado especificado.
   */
  List<Bicicleta> findByEstado(EstadoBicicleta estado);

  /**
   * Busca uma bicicleta por ID com lock pessimista (PESSIMISTIC_WRITE). Este método bloqueia a
   * linha na base de dados até que a transação seja commitada, impedindo que outros utilizadores
   * leiam ou modifiquem a bicicleta simultaneamente.
   *
   * @param id O ID da bicicleta.
   * @return Optional contendo a bicicleta se encontrada.
   */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT b FROM Bicicleta b WHERE b.id = :id")
  Optional<Bicicleta> findByIdWithLock(@Param("id") Long id);
}
