package pt.ul.fc.css.urbanwheels.services;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pt.ul.fc.css.urbanwheels.dto.EstacaoDto;
import pt.ul.fc.css.urbanwheels.entities.Estacao;
import pt.ul.fc.css.urbanwheels.entities.Manutencao;
import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;
import pt.ul.fc.css.urbanwheels.repository.BicicletaRepository;
import pt.ul.fc.css.urbanwheels.repository.EstacaoRepository;
import pt.ul.fc.css.urbanwheels.repository.ManutencaoRepository;
import pt.ul.fc.css.urbanwheels.repository.ViagemRepository;

/** Serviço para gerar relatórios e estatísticas do sistema. */
@Service
public class RelatorioService {

  @Autowired private EstacaoRepository estacaoRepository;

  @Autowired private BicicletaRepository bicicletaRepository;

  @Autowired private ViagemRepository viagemRepository;

  @Autowired private ManutencaoRepository manutencaoRepository;

  /**
   * Quais são as estações com mais bicicletas disponíveis atualmente? (ambos admin e cliente têm
   * acesso)
   * Conta apenas as bicicletas que estão associadas à estação E estão DISPONIVEL.
   */
  @org.springframework.transaction.annotation.Transactional(readOnly = true)
  public List<EstacaoDto> getEstacoesComMaisBicicletasDisponiveis() {
    List<Estacao> estacoes = estacaoRepository.findAll();
    // Forçar o carregamento das bicicletas e estações associadas
    estacoes.forEach(e -> {
      e.getBicicletas().size();
      e.getBicicletas().forEach(b -> {
        if (b.getEstacaoAssociada() != null) {
          b.getEstacaoAssociada().getId();
        }
      });
    });

    return estacoes.stream()
        .sorted(
            (e1, e2) -> {
              long count1 =
                  e1.getBicicletas().stream()
                      .filter(b -> b.getEstacaoAssociada() != null 
                              && b.getEstacaoAssociada().getId().equals(e1.getId())
                              && b.getEstado() == EstadoBicicleta.DISPONIVEL)
                      .count();
              long count2 =
                  e2.getBicicletas().stream()
                      .filter(b -> b.getEstacaoAssociada() != null 
                              && b.getEstacaoAssociada().getId().equals(e2.getId())
                              && b.getEstado() == EstadoBicicleta.DISPONIVEL)
                      .count();
              return Long.compare(count2, count1);
            })
        .map(this::mapEstacaoToDto)
        .collect(Collectors.toList());
  }

  /**
   * Quais são os utilizadores que fizeram mais viagens no último mês? (apenas o admin tem acesso)
   */
  public List<Map<String, Object>> getClientesComMaisViagensUltimoMes() {
    LocalDateTime umMesAtras = LocalDateTime.now().minusMonths(1);

    List<Object[]> results = viagemRepository.findTopClientesByViagemCount(umMesAtras);

    return results.stream()
        .map(
            r -> {
              Map<String, Object> map = new HashMap<>();
              map.put("clienteId", r[0]);
              map.put("numeroViagens", r[1]);
              return map;
            })
        .collect(Collectors.toList());
  }

  /**
   * Qual foi a estação mais utilizada por um determinado utilizador? (apenas o admin tem acesso)
   */
  public Map<String, Object> getEstacaoMaisUtilizadaPorCliente(Long clienteId) {
    List<Object[]> results = viagemRepository.findMostUsedEstacaoByCliente(clienteId);

    if (results.isEmpty()) {
      return null;
    }

    Object[] topResult = results.get(0);
    Map<String, Object> map = new HashMap<>();
    map.put("estacaoId", topResult[0]);
    map.put("numeroUtilizacoes", topResult[1]);

    return map;
  }

  /**
   * Qual é a bicicleta que esteve mais tempo em manutenção no último ano? (ambos admin e cliente
   * têm acesso) Calcula o tempo REAL em SEGUNDOS de cada manutenção finalizada.
   */
  public Map<String, Object> getBicicletaComMaisTempoManutencaoUltimoAno() {
    LocalDateTime umAnoAtras = LocalDateTime.now().minusYears(1);

    // Buscar todas as manutenções do último ano que foram finalizadas
    List<Manutencao> manutencoes =
        manutencaoRepository.findAll().stream()
            .filter(m -> m.getDataInicio().isAfter(umAnoAtras))
            .filter(m -> m.getDataFim() != null) // Apenas finalizadas
            .collect(Collectors.toList());

    if (manutencoes.isEmpty()) {
      return null;
    }

    // Calcular tempo total por bicicleta em SEGUNDOS
    Map<Long, Long> tempoTotalPorBicicleta = new HashMap<>();

    for (Manutencao m : manutencoes) {
      Long bicicletaId = m.getBicicleta().getId();

      // Calcular SEGUNDOS entre dataInicio e dataFim
      long segundos = ChronoUnit.SECONDS.between(m.getDataInicio(), m.getDataFim());

      // Somar ao total da bicicleta
      tempoTotalPorBicicleta.put(
          bicicletaId, tempoTotalPorBicicleta.getOrDefault(bicicletaId, 0L) + segundos);
    }

    // Encontrar a bicicleta com mais tempo
    return tempoTotalPorBicicleta.entrySet().stream()
        .max(Map.Entry.comparingByValue())
        .map(
            entry -> {
              Map<String, Object> result = new HashMap<>();
              result.put("bicicletaId", entry.getKey());
              result.put("tempoTotalSegundos", entry.getValue());

              // Opcional: também incluir o tempo em horas para facilitar a leitura
              long horas = entry.getValue() / 3600;
              result.put("tempoTotalHoras", horas);

              return result;
            })
        .orElse(null);
  }

  /**
   * Quais os administradores que registaram mais operações de manutenção no último mês? (apenas
   * admin tem acesso)
   */
  public List<Map<String, Object>> getAdminsComMaisManutencoes() {
    LocalDateTime umMesAtras = LocalDateTime.now().minusMonths(1);

    List<Object[]> results = manutencaoRepository.findTopAdminsByManutencaoCount(umMesAtras);

    return results.stream()
        .map(
            r -> {
              Map<String, Object> map = new HashMap<>();
              map.put("adminId", r[0]);
              map.put("numeroManutencoes", r[1]);
              return map;
            })
        .collect(Collectors.toList());
  }

  // Método auxiliar para mapear Estacao para DTO
  private EstacaoDto mapEstacaoToDto(Estacao e) {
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
}
