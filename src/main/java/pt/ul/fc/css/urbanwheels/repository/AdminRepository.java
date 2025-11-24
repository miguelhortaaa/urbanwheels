package pt.ul.fc.css.urbanwheels.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pt.ul.fc.css.urbanwheels.entities.Admin;

/**
 * Repositório JPA para a entidade Admin.
 */
@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {
}
