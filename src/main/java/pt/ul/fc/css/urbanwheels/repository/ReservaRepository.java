package pt.ul.fc.css.urbanwheels.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pt.ul.fc.css.urbanwheels.entities.Cliente;
import pt.ul.fc.css.urbanwheels.entities.Reserva;

import java.util.List;
import java.util.Optional;

/**
 * Repositório JPA para a entidade Reserva.
 */
@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    /**
     * Encontra a reserva ativa (sem cancelamento) de um cliente.
     * Uma reserva ativa é aquela cuja bicicleta ainda está RESERVADA.
     */
    Optional<Reserva> findByClienteAndBicicletaEstado(Cliente cliente, pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta estado);

    /**
     * Encontra todas as reservas de um cliente.
     */
    List<Reserva> findByCliente(Cliente cliente);

    /**
     * Encontra a reserva ativa de uma bicicleta específica.
     */
    Optional<Reserva> findByBicicletaIdAndBicicletaEstado(Long bicicletaId, pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta estado);
}


