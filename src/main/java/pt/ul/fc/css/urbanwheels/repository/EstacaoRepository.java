package pt.ul.fc.css.urbanwheels.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pt.ul.fc.css.urbanwheels.entities.Estacao;

@Repository
public interface EstacaoRepository extends JpaRepository<Estacao, Long> {

    Optional<Estacao> findByNome(String nome);
}
