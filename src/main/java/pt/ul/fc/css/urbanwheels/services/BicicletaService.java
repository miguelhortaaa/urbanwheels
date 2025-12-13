package pt.ul.fc.css.urbanwheels.services;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.urbanwheels.dto.BicicletaDto;
import pt.ul.fc.css.urbanwheels.entities.Bicicleta;
import pt.ul.fc.css.urbanwheels.entities.Estacao;
import pt.ul.fc.css.urbanwheels.entities.Manutencao;
import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;
import pt.ul.fc.css.urbanwheels.exceptions.BicicletaNotFoundException;
import pt.ul.fc.css.urbanwheels.exceptions.EstacaoNotFoundException;
import pt.ul.fc.css.urbanwheels.repository.BicicletaRepository;
import pt.ul.fc.css.urbanwheels.repository.EstacaoRepository;

@Service
public class BicicletaService {

  @Autowired private BicicletaRepository bicicletaRepository;

  @Autowired private EstacaoRepository estacaoRepository;

  // CRUD
  @Transactional(readOnly = true)
  public List<BicicletaDto> getAllBicicletas() {
    // Inicializar a coleção manutencoes com fetch join ou acessando size()
    List<Bicicleta> bicicletas = bicicletaRepository.findAll();
    bicicletas.forEach(b -> b.getManutencoes().size()); // força carregamento
    return bicicletas.stream().map(this::mapToDto).collect(Collectors.toList());
  }

  @Transactional(readOnly = true)
  public BicicletaDto getBicicletaById(Long id) {
    Bicicleta b =
        bicicletaRepository.findById(id).orElseThrow(() -> new BicicletaNotFoundException(id));
    b.getManutencoes().size(); // inicializa coleção
    return mapToDto(b);
  }

  @Transactional(readOnly = true)
  public List<BicicletaDto> getBicicletasByEstado(EstadoBicicleta estado) {
    List<Bicicleta> bicicletas = bicicletaRepository.findByEstado(estado);
    bicicletas.forEach(b -> b.getManutencoes().size());
    return bicicletas.stream().map(this::mapToDto).collect(Collectors.toList());
  }

  @Transactional
  public BicicletaDto changeEstado(Long bicicletaId, EstadoBicicleta novoEstado) {
    // Usar lock pessimista para evitar modificações concorrentes
    Bicicleta b =
        bicicletaRepository
            .findByIdWithLock(bicicletaId)
            .orElseThrow(() -> new BicicletaNotFoundException(bicicletaId));

    // Verificar se o estado da bicicleta nao eh EM_USO ou EM_MANUTENCAO
    if (b.getEstado() == EstadoBicicleta.EM_USO && novoEstado == EstadoBicicleta.EM_MANUTENCAO) {
      throw new IllegalStateException(
          "Não é possível colocar a bicicleta "
              + bicicletaId
              + " em manutenção enquanto está EM_USO.");
    }

    b.setEstado(novoEstado);
    bicicletaRepository.save(b);
    b.getManutencoes().size(); // inicializa antes de mapear
    return mapToDto(b);
  }

  @Transactional
  public BicicletaDto createBicicleta(BicicletaDto dto) {

    // Verificar se o estado da bicicleta nao eh EM_USO ou EM_MANUTENCAO
    if (dto.getEstado() == EstadoBicicleta.EM_USO
        || dto.getEstado() == EstadoBicicleta.EM_MANUTENCAO) {
      throw new IllegalArgumentException(
          "Não é possível criar uma bicicleta com estado "
              + dto.getEstado()
              + ". Deve iniciar como DISPONIVEL.");
    }

    // Criar a bicicleta
    Bicicleta b = new Bicicleta();
    b.setModelo(dto.getModelo());
    b.setEstado(dto.getEstado());

    // Se o DTO incluir uma estação, associar a bicicleta
    if (dto.getEstacaoAssociadaId() != null) {
      Estacao estacao =
          estacaoRepository
              .findById(dto.getEstacaoAssociadaId())
              .orElseThrow(() -> new EstacaoNotFoundException(dto.getEstacaoAssociadaId()));

      // Verificar capacidade da estação
      long bicicletasNaEstacao =
          estacao.getBicicletas().stream()
              .filter(
                  bike ->
                      bike.getEstacaoAssociada() != null
                          && bike.getEstacaoAssociada().getId().equals(estacao.getId()))
              .count();

      if (bicicletasNaEstacao >= estacao.getCapacidadeMaxima()) {
        throw new IllegalStateException(
            "Não é possível adicionar bicicleta à estação "
                + estacao.getNome()
                + ". Capacidade máxima atingida ("
                + estacao.getCapacidadeMaxima()
                + ").");
      }

      // Associar a bicicleta à estação
      b.setEstacaoAssociada(estacao);
    }

    // Salvar a bicicleta
    Bicicleta saved = bicicletaRepository.save(b);
    saved.getManutencoes().size(); // inicializa coleção antes do DTO
    return mapToDto(saved);
  }

  @Transactional
  public BicicletaDto moverBicicleta(Long bId, Long estacaoId) {
    // Usar lock pessimista para evitar modificações concorrentes
    Bicicleta b =
        bicicletaRepository
            .findByIdWithLock(bId)
            .orElseThrow(() -> new BicicletaNotFoundException(bId));

    // If estacaoId null, remove from current station
    if (estacaoId == null) {
      b.setEstacaoAssociada(null);
      bicicletaRepository.save(b);
      b.getManutencoes().size();
      return mapToDto(b);
    }

    Estacao estacao =
        estacaoRepository
            .findById(estacaoId)
            .orElseThrow(() -> new EstacaoNotFoundException(estacaoId));

    // Verificar capacidade da estação
    long bicicletasNaEstacao =
        estacao.getBicicletas().stream()
            .filter(
                bike ->
                    bike.getEstacaoAssociada() != null
                        && bike.getEstacaoAssociada().getId().equals(estacao.getId()))
            .count();

    if (bicicletasNaEstacao >= estacao.getCapacidadeMaxima()) {
      throw new IllegalStateException(
          "Não é possível mover a bicicleta para a estação "
              + estacao.getNome()
              + ". Capacidade máxima atingida.");
    }

    // Associar bicicleta à estação
    b.setEstacaoAssociada(estacao);
    bicicletaRepository.save(b);
    b.getManutencoes().size();
    return mapToDto(b);
  }

  @Transactional
  public BicicletaDto reservarBicicleta(Long bicicletaId) {
      Bicicleta b = bicicletaRepository
          .findByIdWithLock(bicicletaId)
          .orElseThrow(() -> new BicicletaNotFoundException(bicicletaId));

      if (b.getEstado() != EstadoBicicleta.DISPONIVEL) {
          throw new IllegalStateException(
              "Não é possível reservar a bicicleta " + bicicletaId + ". Estado atual: " + b.getEstado());
      }

      b.setEstado(EstadoBicicleta.RESERVADA);
      bicicletaRepository.save(b);
      b.getManutencoes().size();
      return mapToDto(b);
  }

  @Transactional
  public BicicletaDto cancelarReserva(Long bicicletaId) {
      Bicicleta b = bicicletaRepository
          .findByIdWithLock(bicicletaId)
          .orElseThrow(() -> new BicicletaNotFoundException(bicicletaId));

      if (b.getEstado() != EstadoBicicleta.RESERVADA) {
          throw new IllegalStateException(
              "Só é possível cancelar reserva se a bicicleta estiver RESERVADA. Estado atual: " + b.getEstado());
      }

      b.setEstado(EstadoBicicleta.DISPONIVEL);
      bicicletaRepository.save(b);
      b.getManutencoes().size();
      return mapToDto(b);
  }

  // Mapping
  public BicicletaDto mapToDto(Bicicleta b) {
    Long estacaoAssociadaId;
    if (b.getEstacaoAssociada() != null) {
      estacaoAssociadaId = b.getEstacaoAssociada().getId();
    } else {
      estacaoAssociadaId = null;
    }

    List<Long> manutencoesIds =
        b.getManutencoes().stream().map(Manutencao::getId).collect(Collectors.toList());

    return new BicicletaDto(
        b.getId(), b.getModelo(), b.getEstado(), estacaoAssociadaId, manutencoesIds);
  }

  public Bicicleta mapToEntity(BicicletaDto dto) {
    Bicicleta b = new Bicicleta();
    b.setId(dto.getId());
    b.setModelo(dto.getModelo());
    b.setEstado(dto.getEstado());
    return b;
  }
}
