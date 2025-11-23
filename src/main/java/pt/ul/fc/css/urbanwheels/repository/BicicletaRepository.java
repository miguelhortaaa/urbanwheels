package pt.ul.fc.css.urbanwheels.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pt.ul.fc.css.urbanwheels.entities.Bicicleta;
import pt.ul.fc.css.urbanwheels.entities.Estacao;
import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;

/**
 * Repositório JPA que trata do acesso à base de dados da entidade Bicicleta.
 * Fornece operações CRUD automáticas e permite definir queries específicas.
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
}
