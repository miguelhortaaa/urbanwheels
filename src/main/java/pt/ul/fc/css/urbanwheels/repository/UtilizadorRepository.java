package pt.ul.fc.css.urbanwheels.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pt.ul.fc.css.urbanwheels.entities.Utilizador;

/**
 * Repositório JPA para a entidade Utilizador.
 */
@Repository
public interface UtilizadorRepository extends JpaRepository<Utilizador, Long> {

    Optional<Utilizador> findByEmail(String email);
}
