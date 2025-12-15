package pt.ul.fc.css.urbanwheels.services;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.urbanwheels.dto.EstacaoDto;
import pt.ul.fc.css.urbanwheels.entities.Estacao;
import pt.ul.fc.css.urbanwheels.exceptions.BusinessRuleException;
import pt.ul.fc.css.urbanwheels.exceptions.EstacaoNotFoundException;
import pt.ul.fc.css.urbanwheels.repository.EstacaoRepository;

/**
 * Serviço responsável pela lógica de negócio das estações. é como que uma camada intermédia entre o
 * controlador e a camada de dados.
 */
@Service
public class EstacaoService {

  @Autowired private EstacaoRepository estacaoRepository;

  // @Autowired
  // private BicicletaService bicicletaService;

  // obtém lista de todas as estações
  @Transactional(readOnly = true)
  public List<EstacaoDto> getAllEstacoes() {
    List<Estacao> estacoes = estacaoRepository.findAll();
    return estacoes.stream().map(this::mapToDto).collect(Collectors.toList());
  }

  // obtém estação por id
  @Transactional(readOnly = true)
  public EstacaoDto getEstacaoById(Long id) {
    Estacao estacao =
        estacaoRepository.findById(id).orElseThrow(() -> new EstacaoNotFoundException(id));
    return mapToDto(estacao);
  }

  // cria uma nova estação, utilizando @Transactional para garantir atomicidade
  @Transactional
  public EstacaoDto createEstacao(EstacaoDto dto) {
    // Validações simples
    if (dto.getNome() == null || dto.getNome().isBlank()) {
      throw new BusinessRuleException("O nome da estação não pode ser vazio.");
    }

    if (dto.getCapacidadeMaxima() <= 0) {
      throw new BusinessRuleException("A capacidade máxima deve ser maior que zero.");
    }

    // Verificar se já existe estação com o mesmo nome
    estacaoRepository
        .findByNome(dto.getNome())
        .ifPresent(
            e -> {
              throw new BusinessRuleException(
                  "Já existe uma estação com o nome '" + dto.getNome() + "'.");
            });

    // Garantir precisão de 6 casas decimais para coordenadas
    double lat = Math.round(dto.getLatitude() * 1000000.0) / 1000000.0;
    double lon = Math.round(dto.getLongitude() * 1000000.0) / 1000000.0;
    dto.setLatitude(lat);
    dto.setLongitude(lon);

    Estacao estacao = mapToEntity(dto);
    Estacao saved = estacaoRepository.save(estacao);
    return mapToDto(saved);
  }

  // métodos auxiliares de mapeamento entre entidade e DTO

  private EstacaoDto mapToDto(Estacao e) {
    List<Long> bicicletaIds =
        e.getBicicletas().stream().map(b -> b.getId()).collect(Collectors.toList());

    return new EstacaoDto(
        e.getId(),
        e.getNome(),
        e.getLatitude(),
        e.getLongitude(),
        e.getCapacidadeMaxima(),
        bicicletaIds);
  }

  private Estacao mapToEntity(EstacaoDto dto) {
    Estacao estacao = new Estacao();
    estacao.setId(dto.getId()); // pode ser null numa criação
    estacao.setNome(dto.getNome());
    estacao.setLatitude(dto.getLatitude());
    estacao.setLongitude(dto.getLongitude());
    estacao.setCapacidadeMaxima(dto.getCapacidadeMaxima());
    return estacao;
  }
}
