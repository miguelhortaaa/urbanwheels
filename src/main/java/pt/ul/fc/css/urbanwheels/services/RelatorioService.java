package pt.ul.fc.css.urbanwheels.services;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pt.ul.fc.css.urbanwheels.dto.EstacaoDto;
import pt.ul.fc.css.urbanwheels.entities.Estacao;
import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;
import pt.ul.fc.css.urbanwheels.repository.BicicletaRepository;
import pt.ul.fc.css.urbanwheels.repository.EstacaoRepository;
import pt.ul.fc.css.urbanwheels.repository.ManutencaoRepository;
import pt.ul.fc.css.urbanwheels.repository.ViagemRepository;

/**
 * Serviço para gerar relatórios e estatísticas do sistema.
 */
@Service
public class RelatorioService {

    @Autowired
    private EstacaoRepository estacaoRepository;

    @Autowired
    private BicicletaRepository bicicletaRepository;

    @Autowired
    private ViagemRepository viagemRepository;

    @Autowired
    private ManutencaoRepository manutencaoRepository;



    /**
     * Quais são as estações com mais bicicletas disponíveis atualmente?
     * (ambos admin e cliente têm acesso)
     */
    public List<EstacaoDto> getEstacoesComMaisBicicletasDisponiveis() {
        List<Estacao> estacoes = estacaoRepository.findAll();

        return estacoes.stream()
                .sorted((e1, e2) -> {
                    long count1 = e1.getBicicletas().stream()
                            .filter(b -> b.getEstado() == EstadoBicicleta.DISPONIVEL)
                            .count();
                    long count2 = e2.getBicicletas().stream()
                            .filter(b -> b.getEstado() == EstadoBicicleta.DISPONIVEL)
                            .count();
                    return Long.compare(count2, count1);
                })
                .map(this::mapEstacaoToDto)
                .collect(Collectors.toList());
    }

    /**
     * Quais são os utilizadores que fizeram mais viagens no último mês?
     * (apenas o admin tem acesso)
     */
    public List<Map<String, Object>> getClientesComMaisViagensUltimoMes() {
        LocalDateTime umMesAtras = LocalDateTime.now().minusMonths(1);

        List<Object[]> results = viagemRepository.findTopClientesByViagemCount(umMesAtras);

        return results.stream()
                .map(r -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("clienteId", r[0]);
                    map.put("numeroViagens", r[1]);
                    return map;
                })
                .collect(Collectors.toList());
    }

    /**
     * Qual foi a estação mais utilizada por um determinado utilizador?
     * (apenas o admin tem acesso)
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
     * Qual é a bicicleta que esteve mais tempo em manutenção no último ano?
     * (ambos admin e cliente têm acesso)
     * Nota: Retorna a bicicleta com mais manutenções como aproximação.
     */
    public Map<String, Object> getBicicletaComMaisTempoManutencaoUltimoAno() {
        LocalDateTime umAnoAtras = LocalDateTime.now().minusYears(1);

        List<Object[]> results = manutencaoRepository.findBicicletaComMaisTempoManutencao(umAnoAtras);

        if (results.isEmpty()) {
            return null;
        }

        Object[] topResult = results.get(0);
        Map<String, Object> map = new HashMap<>();
        map.put("bicicletaId", topResult[0]);
        map.put("numeroManutencoes", topResult[1]);

        return map;
    }

    /**
     * Quais os administradores que registaram mais operações de manutenção no último mês?
     * (apenas admin tem acesso)
     */
    public List<Map<String, Object>> getAdminsComMaisManutencoes() {
        LocalDateTime umMesAtras = LocalDateTime.now().minusMonths(1);

        List<Object[]> results = manutencaoRepository.findTopAdminsByManutencaoCount(umMesAtras);

        return results.stream()
                .map(r -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("adminId", r[0]);
                    map.put("numeroManutencoes", r[1]);
                    return map;
                })
                .collect(Collectors.toList());
    }

    // Método auxiliar para mapear Estacao para DTO
    private EstacaoDto mapEstacaoToDto(Estacao e) {
        List<Long> bicicletaIds = e.getBicicletas().stream()
                .map(b -> b.getId())
                .collect(Collectors.toList());

        return new EstacaoDto(
                e.getId(),
                e.getNome(),
                e.getLatitude(),
                e.getLongitude(),
                e.getCapacidadeMaxima(),
                bicicletaIds
        );
    }
}
