package pt.ul.fc.css.urbanwheels.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pt.ul.fc.css.urbanwheels.entities.Estacao;



/**
 * Repositório JPA que trata do acesso à base de dados da entidade Estacao.
 * fornece operações CRUD automáticas e permite definir queries específicas.
 * tal como nas Pls.
 */
@Repository
public interface EstacaoRepository extends JpaRepository<Estacao, Long> {

    Optional<Estacao> findByNome(String nome);
}
