package pt.ul.fc.css.urbanwheels.repository;

import java.util.List;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import pt.ul.fc.css.urbanwheels.entities.Cliente;
import pt.ul.fc.css.urbanwheels.entities.Estacao;
import pt.ul.fc.css.urbanwheels.entities.Viagem;

/**
 * Repositório JPA para a entidade Viagem.
 */
@Repository
public interface ViagemRepository extends JpaRepository<Viagem, Long> {

    List<Viagem> findByClienteAndFimViagemIsNull(Cliente cliente);

    List<Viagem> findByCliente(Cliente cliente);

    List<Viagem> findByEstacaoOrigemAndEstacaoDestino(Estacao origem, Estacao destino);

    @Query("SELECT v FROM Viagem v WHERE v.cliente.id = :clienteId AND v.inicioViagem >= :startDate")
    List<Viagem> findByClienteIdAndInicioViagemAfter(@Param("clienteId") Long clienteId, @Param("startDate") LocalDateTime startDate);

    @Query("SELECT v.cliente.id, COUNT(v) FROM Viagem v WHERE v.inicioViagem >= :startDate GROUP BY v.cliente.id ORDER BY COUNT(v) DESC")
    List<Object[]> findTopClientesByViagemCount(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT v.estacaoOrigem.id, COUNT(v) FROM Viagem v WHERE v.cliente.id = :clienteId GROUP BY v.estacaoOrigem.id ORDER BY COUNT(v) DESC")
    List<Object[]> findMostUsedEstacaoByCliente(@Param("clienteId") Long clienteId);
}
