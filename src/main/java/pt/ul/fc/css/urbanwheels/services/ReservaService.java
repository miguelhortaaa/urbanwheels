package pt.ul.fc.css.urbanwheels.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.urbanwheels.dto.ReservaDto;
import pt.ul.fc.css.urbanwheels.entities.Bicicleta;
import pt.ul.fc.css.urbanwheels.entities.Cliente;
import pt.ul.fc.css.urbanwheels.entities.Reserva;
import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;
import pt.ul.fc.css.urbanwheels.exceptions.BicicletaNotFoundException;
import pt.ul.fc.css.urbanwheels.exceptions.BusinessRuleException;
import pt.ul.fc.css.urbanwheels.exceptions.EstacaoNotFoundException;
import pt.ul.fc.css.urbanwheels.exceptions.UtilizadorNotFoundException;
import pt.ul.fc.css.urbanwheels.repository.BicicletaRepository;
import pt.ul.fc.css.urbanwheels.repository.ClienteRepository;
import pt.ul.fc.css.urbanwheels.repository.EstacaoRepository;
import pt.ul.fc.css.urbanwheels.repository.ReservaRepository;

import java.time.LocalDateTime;

/**
 * Serviço para gerir reservas de bicicletas.
 */
@Service
public class ReservaService {

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private BicicletaRepository bicicletaRepository;

    @Autowired
    private EstacaoRepository estacaoRepository;

    /**
     * Reserva uma bicicleta para um cliente.
     * Valida que o cliente não tenha já uma reserva ativa e que a bicicleta esteja disponível.
     * Verifica também se a bicicleta está na estação especificada.
     */
    @Transactional
    public ReservaDto reservarBicicleta(Long clienteId, Long bicicletaId, Long estacaoId) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new UtilizadorNotFoundException(clienteId));

        Bicicleta bicicleta = bicicletaRepository.findByIdWithLock(bicicletaId)
                .orElseThrow(() -> new BicicletaNotFoundException(bicicletaId));

        // Verificar se o cliente já tem uma reserva ativa
        reservaRepository.findByClienteAndBicicletaEstado(cliente, EstadoBicicleta.RESERVADA)
                .ifPresent(r -> {
                    throw new BusinessRuleException(
                            "O cliente " + clienteId + " já tem uma reserva ativa da bicicleta " + r.getBicicleta().getId());
                });

        // Verificar se a bicicleta está disponível
        if (bicicleta.getEstado() != EstadoBicicleta.DISPONIVEL) {
            throw new BusinessRuleException(
                    "A bicicleta " + bicicletaId + " não está disponível. Estado atual: " + bicicleta.getEstado());
        }

        // Verificar se a bicicleta já está reservada por outro cliente
        reservaRepository.findByBicicletaIdAndBicicletaEstado(bicicletaId, EstadoBicicleta.RESERVADA)
                .ifPresent(r -> {
                    throw new BusinessRuleException(
                            "A bicicleta " + bicicletaId + " já está reservada por outro cliente.");
                });

        // Verificar se a estação existe
        estacaoRepository.findById(estacaoId)
                .orElseThrow(() -> new EstacaoNotFoundException(estacaoId));

        // Verificar se a bicicleta está na estação especificada
        if (bicicleta.getEstacaoAssociada() == null
                || !bicicleta.getEstacaoAssociada().getId().equals(estacaoId)) {
            throw new BusinessRuleException(
                    "A bicicleta " + bicicletaId + " não está na estação " + estacaoId);
        }

        // Criar a reserva
        Reserva reserva = new Reserva(cliente, bicicleta, LocalDateTime.now());
        reserva = reservaRepository.save(reserva);

        // Alterar estado da bicicleta para RESERVADA
        bicicleta.setEstado(EstadoBicicleta.RESERVADA);
        bicicletaRepository.save(bicicleta);

        return mapToDto(reserva);
    }

    /**
     * Método auxiliar para mapear Reserva para ReservaDto
     */
    private ReservaDto mapToDto(Reserva r) {
        return new ReservaDto(
                r.getId(),
                r.getCliente().getId(),
                r.getBicicleta().getId(),
                r.getDataReserva()
        );
    }

    /**
     * Cancela uma reserva de um cliente.
     * Cancela a única reserva ativa que o cliente tiver.
     */
    @Transactional
    public void cancelarReserva(Long clienteId) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new UtilizadorNotFoundException(clienteId));

        // Encontrar a reserva ativa do cliente
        Reserva reserva = reservaRepository.findByClienteAndBicicletaEstado(cliente, EstadoBicicleta.RESERVADA)
                .orElseThrow(() -> new BusinessRuleException(
                        "O cliente " + clienteId + " não tem nenhuma reserva ativa."));

        Bicicleta bicicleta = reserva.getBicicleta();
        
        // Usar lock pessimista para evitar race conditions
        Bicicleta bicicletaLocked = bicicletaRepository.findByIdWithLock(bicicleta.getId())
                .orElseThrow(() -> new BicicletaNotFoundException(bicicleta.getId()));

        // Alterar estado da bicicleta para DISPONIVEL
        bicicletaLocked.setEstado(EstadoBicicleta.DISPONIVEL);
        bicicletaRepository.save(bicicletaLocked);

        // Remover a reserva
        reservaRepository.delete(reserva);
    }

    /**
     * Cancela uma reserva de um cliente por bicicleta específica.
     * Verifica que a reserva pertence ao cliente.
     */
    @Transactional
    public void cancelarReserva(Long clienteId, Long bicicletaId) {
        // Verificar se o cliente existe
        if (!clienteRepository.existsById(clienteId)) {
            throw new UtilizadorNotFoundException(clienteId);
        }

        Bicicleta bicicleta = bicicletaRepository.findByIdWithLock(bicicletaId)
                .orElseThrow(() -> new BicicletaNotFoundException(bicicletaId));

        // Verificar se existe uma reserva ativa para esta bicicleta
        Reserva reserva = reservaRepository.findByBicicletaIdAndBicicletaEstado(bicicletaId, EstadoBicicleta.RESERVADA)
                .orElseThrow(() -> new BusinessRuleException(
                        "Não existe uma reserva ativa para a bicicleta " + bicicletaId));

        // Verificar se a reserva pertence ao cliente
        if (!reserva.getCliente().getId().equals(clienteId)) {
            throw new BusinessRuleException(
                    "A bicicleta " + bicicletaId + " está reservada por outro cliente.");
        }

        // Alterar estado da bicicleta para DISPONIVEL
        bicicleta.setEstado(EstadoBicicleta.DISPONIVEL);
        bicicletaRepository.save(bicicleta);

        // Remover a reserva
        reservaRepository.delete(reserva);
    }

    /**
     * Verifica se uma bicicleta pode ser levantada por um cliente.
     * A bicicleta deve estar RESERVADA e a reserva deve pertencer ao cliente.
     */
    public boolean podeLevantarBicicleta(Long clienteId, Long bicicletaId) {
        Bicicleta bicicleta = bicicletaRepository.findById(bicicletaId)
                .orElseThrow(() -> new BicicletaNotFoundException(bicicletaId));

        if (bicicleta.getEstado() != EstadoBicicleta.RESERVADA) {
            return false;
        }

        Reserva reserva = reservaRepository.findByBicicletaIdAndBicicletaEstado(bicicletaId, EstadoBicicleta.RESERVADA)
                .orElse(null);

        return reserva != null && reserva.getCliente().getId().equals(clienteId);
    }

    /**
     * Verifica se um cliente tem uma reserva ativa (independentemente da bicicleta).
     */
    public boolean clienteTemReservaAtiva(Long clienteId) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new UtilizadorNotFoundException(clienteId));
        
        return reservaRepository.findByClienteAndBicicletaEstado(cliente, EstadoBicicleta.RESERVADA)
                .isPresent();
    }

    /**
     * Obtém a bicicleta reservada por um cliente (se tiver reserva ativa).
     */
    public Long getBicicletaReservadaPorCliente(Long clienteId) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new UtilizadorNotFoundException(clienteId));
        
        return reservaRepository.findByClienteAndBicicletaEstado(cliente, EstadoBicicleta.RESERVADA)
                .map(r -> r.getBicicleta().getId())
                .orElse(null);
    }

    /**
     * Remove a reserva quando a bicicleta é levantada (transforma-se em viagem).
     */
    @Transactional
    public void removerReservaAoLevantar(Long bicicletaId) {
        Reserva reserva = reservaRepository.findByBicicletaIdAndBicicletaEstado(bicicletaId, EstadoBicicleta.RESERVADA)
                .orElse(null);

        if (reserva != null) {
            reservaRepository.delete(reserva);
        }
    }

    public ReservaDto getReservaAtiva(Long clienteId) {
    Cliente cliente = clienteRepository.findById(clienteId)
        .orElseThrow(() -> new UtilizadorNotFoundException(clienteId));

    return reservaRepository.findByClienteAndBicicletaEstado(cliente, EstadoBicicleta.RESERVADA)
            .map(this::mapToDto)
            .orElse(null);
        }

}

