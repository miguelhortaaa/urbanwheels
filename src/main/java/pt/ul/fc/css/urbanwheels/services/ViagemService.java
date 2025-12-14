package pt.ul.fc.css.urbanwheels.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.urbanwheels.dto.ViagemDto;
import pt.ul.fc.css.urbanwheels.entities.Bicicleta;
import pt.ul.fc.css.urbanwheels.entities.Cliente;
import pt.ul.fc.css.urbanwheels.entities.Estacao;
import pt.ul.fc.css.urbanwheels.entities.Viagem;
import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;
import pt.ul.fc.css.urbanwheels.exceptions.BicicletaNotFoundException;
import pt.ul.fc.css.urbanwheels.exceptions.BusinessRuleException;
import pt.ul.fc.css.urbanwheels.exceptions.EstacaoNotFoundException;
import pt.ul.fc.css.urbanwheels.exceptions.UtilizadorNotFoundException;
import pt.ul.fc.css.urbanwheels.repository.BicicletaRepository;
import pt.ul.fc.css.urbanwheels.repository.ClienteRepository;
import pt.ul.fc.css.urbanwheels.repository.EstacaoRepository;
import pt.ul.fc.css.urbanwheels.repository.ViagemRepository;

@Service
public class ViagemService {

  @Autowired private ViagemRepository viagemRepository;

  @Autowired private ClienteRepository clienteRepository;

  @Autowired private BicicletaRepository bicicletaRepository;

  @Autowired private EstacaoRepository estacaoRepository;

  @Autowired private ReservaService reservaService;

  // K. Levantar bicicleta (iniciar viagem)
  @Transactional
  public ViagemDto levantarBicicleta(Long clienteId, Long bicicletaId, Long estacaoId) {

    Cliente cliente =
        clienteRepository
            .findById(clienteId)
            .orElseThrow(() -> new UtilizadorNotFoundException(clienteId));

    // Verificar se o cliente já tem uma viagem em curso
    List<Viagem> viagensEmCurso = viagemRepository.findByClienteAndFimViagemIsNull(cliente);
    if (!viagensEmCurso.isEmpty()) {
      throw new BusinessRuleException("O cliente " + clienteId + " já tem uma viagem em curso.");
    }

    // Buscar bicicleta com lock pessimista para evitar race conditions
    Bicicleta bicicleta =
        bicicletaRepository
            .findByIdWithLock(bicicletaId)
            .orElseThrow(() -> new BicicletaNotFoundException(bicicletaId));

    // Verificar se o cliente tem uma reserva ativa
    boolean clienteTemReserva = reservaService.clienteTemReservaAtiva(clienteId);
    
    if (clienteTemReserva) {
      // Se o cliente tem uma reserva, só pode levantar a bicicleta que reservou
      Long bicicletaReservadaId = reservaService.getBicicletaReservadaPorCliente(clienteId);
      
      if (!bicicletaId.equals(bicicletaReservadaId)) {
        throw new BusinessRuleException(
            "O cliente " + clienteId + " tem uma reserva ativa da bicicleta " + bicicletaReservadaId 
            + ". Deve cancelar a reserva ou levantar a bicicleta reservada antes de levantar outra.");
      }
      
      // Verificar se a bicicleta reservada está RESERVADA
      if (bicicleta.getEstado() != EstadoBicicleta.RESERVADA) {
        throw new BusinessRuleException(
            "A bicicleta " + bicicletaId + " está reservada pelo cliente, mas não está no estado RESERVADA.");
      }
      
      // Verificar se o cliente pode levantar esta bicicleta (validação adicional)
      if (!reservaService.podeLevantarBicicleta(clienteId, bicicletaId)) {
        throw new BusinessRuleException(
            "A bicicleta " + bicicletaId + " não está reservada por este cliente.");
      }
    } else {
      // // Se o cliente não tem reserva, só pode levantar bicicletas DISPONIVEL
      // if (bicicleta.getEstado() == EstadoBicicleta.RESERVADA) {
      //   throw new BusinessRuleException(
      //       "A bicicleta " + bicicletaId + " está reservada por outro cliente.");
      // }
      
      // if (bicicleta.getEstado() != EstadoBicicleta.DISPONIVEL) {
      //   throw new BusinessRuleException(
      //       "A bicicleta " + bicicletaId + " não está disponível. Estado atual: " + bicicleta.getEstado());
      // }

      // Se o cliente nao tem reserva nao pode levantar bicicleta, o fluxo é disponivel -> reservada -> levantar
      throw new BusinessRuleException(
        "A bicicleta " + bicicletaId + " não está reservada. A bicicleta precisa estar reservada para poder ser levantada.");
    }

    Estacao estacao =
        estacaoRepository
            .findById(estacaoId)
            .orElseThrow(() -> new EstacaoNotFoundException(estacaoId));

    // Verificar se a bicicleta está nesta estação
    if (bicicleta.getEstacaoAssociada() == null
        || !bicicleta.getEstacaoAssociada().getId().equals(estacaoId)) {
      throw new BusinessRuleException(
          "A bicicleta " + bicicletaId + " não está na estação " + estacaoId);
    }

    // Criar a viagem
    Viagem viagem = new Viagem(LocalDateTime.now(), cliente, bicicleta, estacao);

    // Remover a reserva (pois está a ser transformada em viagem)
    reservaService.removerReservaAoLevantar(bicicletaId);

    // Alterar estado da bicicleta para EM_USO
    bicicleta.setEstado(EstadoBicicleta.EM_USO);

    // Desassociar bicicleta da estação
    bicicleta.setEstacaoAssociada(null);

    viagemRepository.save(viagem);
    bicicletaRepository.save(bicicleta);

    return mapToDto(viagem);
  }

  // L. Entregar bicicleta (terminar viagem)
  @Transactional
  public ViagemDto entregarBicicleta(Long clienteId, Long estacaoDestinoId) {

    Cliente cliente =
        clienteRepository
            .findById(clienteId)
            .orElseThrow(() -> new UtilizadorNotFoundException(clienteId));

    // Obter a viagem em curso do cliente
    List<Viagem> viagensEmCurso = viagemRepository.findByClienteAndFimViagemIsNull(cliente);

    if (viagensEmCurso.isEmpty()) {
      throw new BusinessRuleException(
          "O cliente " + clienteId + " não tem nenhuma viagem em curso.");
    }

    Viagem viagem = viagensEmCurso.get(0);

    // Buscar bicicleta com lock pessimista para evitar race conditions
    Bicicleta bicicleta =
        bicicletaRepository
            .findByIdWithLock(viagem.getBicicleta().getId())
            .orElseThrow(() -> new BicicletaNotFoundException(viagem.getBicicleta().getId()));

    Estacao estacaoDestino =
        estacaoRepository
            .findById(estacaoDestinoId)
            .orElseThrow(() -> new EstacaoNotFoundException(estacaoDestinoId));

    // Verificar capacidade da estação
    long bicicletasNaEstacao =
        estacaoDestino.getBicicletas().stream()
            .filter(
                b ->
                    b.getEstacaoAssociada() != null
                        && b.getEstacaoAssociada().getId().equals(estacaoDestinoId))
            .count();

    if (bicicletasNaEstacao >= estacaoDestino.getCapacidadeMaxima()) {
      throw new BusinessRuleException(
          "Não é possível entregar a bicicleta na estação "
              + estacaoDestino.getNome()
              + ". Capacidade máxima atingida.");
    }

    // Finalizar a viagem
    viagem.setFimViagem(LocalDateTime.now());
    viagem.setEstacaoDestino(estacaoDestino);

    // Alterar estado da bicicleta para DISPONIVEL
    bicicleta.setEstado(EstadoBicicleta.DISPONIVEL);

    // Associar bicicleta à estação de destino
    bicicleta.setEstacaoAssociada(estacaoDestino);

    viagemRepository.save(viagem);
    bicicletaRepository.save(bicicleta);

    return mapToDto(viagem);
  }

  // Listar todas as viagens
  public List<ViagemDto> listarViagens() {
    return viagemRepository.findAll().stream().map(this::mapToDto).collect(Collectors.toList());
  }

  // Obter detalhes de uma viagem
  public ViagemDto getViagemById(Long id) {
    Viagem viagem =
        viagemRepository
            .findById(id)
            .orElseThrow(
                () -> new BusinessRuleException("Viagem com id " + id + " não encontrada."));
    return mapToDto(viagem);
  }

  // Listar viagens de um cliente
  public List<ViagemDto> listarViagensPorCliente(Long clienteId) {
    Cliente cliente =
        clienteRepository
            .findById(clienteId)
            .orElseThrow(() -> new UtilizadorNotFoundException(clienteId));

    return viagemRepository.findByCliente(cliente).stream()
        .map(this::mapToDto)
        .collect(Collectors.toList());
  }

  // Listar viagens entre duas estações específicas
  public List<ViagemDto> listarViagensPorEstacoes(Long origemId, Long destinoId) {
    Estacao origem =
        estacaoRepository
            .findById(origemId)
            .orElseThrow(() -> new EstacaoNotFoundException(origemId));
    Estacao destino =
        estacaoRepository
            .findById(destinoId)
            .orElseThrow(() -> new EstacaoNotFoundException(destinoId));

    return viagemRepository.findByEstacaoOrigemAndEstacaoDestino(origem, destino).stream()
        .map(this::mapToDto)
        .collect(Collectors.toList());
  }

  // M. Reservar bicicleta
  public pt.ul.fc.css.urbanwheels.dto.ReservaDto reservarBicicleta(Long clienteId, Long bicicletaId, Long estacaoId) {
    return reservaService.reservarBicicleta(clienteId, bicicletaId, estacaoId);
  }

  // N. Cancelar reserva
  public void cancelarReserva(Long clienteId) {
    reservaService.cancelarReserva(clienteId);
  }

  public List<ViagemDto> getViagensAtivas(Long clienteId) {
    Cliente cliente = clienteRepository.findById(clienteId)
        .orElseThrow(() -> new UtilizadorNotFoundException(clienteId));

    return viagemRepository.findByClienteAndFimViagemIsNull(cliente)
            .stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
  }


  // Método de mapeamento
  private ViagemDto mapToDto(Viagem v) {
    return new ViagemDto(
        v.getId(),
        v.getInicioViagem(),
        v.getFimViagem(),
        v.getCliente().getId(),
        v.getBicicleta().getId(),
        v.getEstacaoOrigem().getId(),
        v.getEstacaoDestino() != null ? v.getEstacaoDestino().getId() : null);
  }
}
