package pt.ul.fc.css.urbanwheels.weatherwise.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.urbanwheels.weatherwise.business.exception.ApplicationException;
import pt.ul.fc.css.urbanwheels.weatherwise.dto.PrevisaoDto;
import pt.ul.fc.css.urbanwheels.weatherwise.entities.Localidade;
import pt.ul.fc.css.urbanwheels.weatherwise.entities.Previsao;
import pt.ul.fc.css.urbanwheels.weatherwise.repository.LocalidadeRepository;
import pt.ul.fc.css.urbanwheels.weatherwise.repository.PrevisaoRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class WeatherWiseService {

    @Autowired
    private LocalidadeRepository localidadeRepository;

    @Autowired
    private PrevisaoRepository previsaoRepository;

    /**
     * Obtém previsão para uma localização (latitude/longitude) e data.
     * Se não houver previsão exata, estima com base nos últimos 5 dias.
     */
    @Transactional(readOnly = true)
    public PrevisaoDto getPrevisaoPorLocalizacaoEData(double latitude, double longitude, LocalDate data) 
            throws ApplicationException {
        // Tentar encontrar localidade por coordenadas (primeiro busca exata, depois com tolerância)
        Optional<Localidade> localidadeOpt = localidadeRepository.findByLatitudeAndLongitude(latitude, longitude);
        
        // Se não encontrar com busca exata, tentar com tolerância (para lidar com diferenças de precisão)
        if (localidadeOpt.isEmpty()) {
            localidadeOpt = localidadeRepository.findByLatitudeAndLongitudeWithTolerance(latitude, longitude);
        }
        
        if (localidadeOpt.isEmpty()) {
            throw new ApplicationException("Localidade não encontrada para as coordenadas fornecidas: " + latitude + ", " + longitude);
        }

        Localidade localidade = localidadeOpt.get();
        String nomeLocalidade = localidade.getNome() != null ? localidade.getNome() : 
            String.format("(%.6f, %.6f)", latitude, longitude);

        // Tentar obter previsão exata para a data
        Optional<Previsao> previsaoOpt = previsaoRepository.findByLocalidadeIdAndDataDia(
            localidade.getId(), data);

        if (previsaoOpt.isPresent()) {
            Previsao previsao = previsaoOpt.get();
            return new PrevisaoDto(
                previsao.getCondicao(),
                previsao.getTemperatura(),
                previsao.getDataDia(),
                nomeLocalidade
            );
        }

        // Se não houver previsão exata, estimar com base nos últimos 5 dias
        List<Previsao> ultimasPrevisoes = previsaoRepository.findByLocalidadeIdOrderByDataDiaDesc(localidade.getId());
        
        if (ultimasPrevisoes.size() < 5) {
            throw new ApplicationException(
                "Não foram encontradas previsões suficientes. Encontradas " + 
                ultimasPrevisoes.size() + " de 5.");
        }

        // Pegar os últimos 5 dias
        List<Previsao> ultimos5Dias = ultimasPrevisoes.subList(0, Math.min(5, ultimasPrevisoes.size()));

        // Calcular temperatura média
        double temperaturaMedia = ultimos5Dias.stream()
            .mapToDouble(Previsao::getTemperatura)
            .average()
            .orElse(0.0);

        // Calcular moda da condição
        String condicaoModa = calcularModaCondicao(ultimos5Dias);

        return new PrevisaoDto(
            condicaoModa,
            temperaturaMedia,
            data,
            nomeLocalidade
        );
    }

    /**
     * Estima previsão usando os últimos N dias de dados.
     * Retorna a moda (condição mais frequente) dos últimos dias.
     */
    @Transactional(readOnly = true)
    public String estimarPrevisao(String autor, double latitude, double longitude, int dias) 
            throws ApplicationException {
        Optional<Localidade> localidadeOpt = localidadeRepository.findByLatitudeAndLongitude(latitude, longitude);
        
        if (localidadeOpt.isEmpty()) {
            localidadeOpt = localidadeRepository.findByLatitudeAndLongitudeWithTolerance(latitude, longitude);
        }
        
        if (localidadeOpt.isEmpty()) {
            throw new ApplicationException("Localidade não encontrada para as coordenadas fornecidas");
        }

        Localidade localidade = localidadeOpt.get();
        List<Previsao> ultimasPrevisoes = previsaoRepository.findByLocalidadeIdOrderByDataDiaDesc(localidade.getId());
        
        if (ultimasPrevisoes.size() < dias) {
            throw new ApplicationException(
                "Não foram encontradas previsões suficientes. Encontradas " + 
                ultimasPrevisoes.size() + " de " + dias + ".");
        }

        // Pegar os últimos N dias
        List<Previsao> ultimosNDias = ultimasPrevisoes.subList(0, Math.min(dias, ultimasPrevisoes.size()));
        
        return calcularModaCondicao(ultimosNDias);
    }

    /**
     * Estima temperatura média usando os últimos N dias de dados.
     */
    @Transactional(readOnly = true)
    public double estimarTemperatura(String autor, double latitude, double longitude, int dias) 
            throws ApplicationException {
        Optional<Localidade> localidadeOpt = localidadeRepository.findByLatitudeAndLongitude(latitude, longitude);
        
        if (localidadeOpt.isEmpty()) {
            localidadeOpt = localidadeRepository.findByLatitudeAndLongitudeWithTolerance(latitude, longitude);
        }
        
        if (localidadeOpt.isEmpty()) {
            throw new ApplicationException("Localidade não encontrada para as coordenadas fornecidas");
        }

        Localidade localidade = localidadeOpt.get();
        List<Previsao> ultimasPrevisoes = previsaoRepository.findByLocalidadeIdOrderByDataDiaDesc(localidade.getId());
        
        if (ultimasPrevisoes.size() < dias) {
            throw new ApplicationException(
                "Não foram encontradas previsões suficientes. Encontradas " + 
                ultimasPrevisoes.size() + " de " + dias + ".");
        }

        // Pegar os últimos N dias
        List<Previsao> ultimosNDias = ultimasPrevisoes.subList(0, Math.min(dias, ultimasPrevisoes.size()));
        
        // Calcular temperatura média
        return ultimosNDias.stream()
            .mapToDouble(Previsao::getTemperatura)
            .average()
            .orElse(0.0);
    }

    /**
     * Calcula a moda (valor mais frequente) da condição climática.
     */
    private String calcularModaCondicao(List<Previsao> previsoes) {
        java.util.Map<String, Integer> contagem = new java.util.HashMap<>();
        
        for (Previsao p : previsoes) {
            contagem.put(p.getCondicao(), contagem.getOrDefault(p.getCondicao(), 0) + 1);
        }

        String moda = null;
        int maxCount = 0;

        for (java.util.Map.Entry<String, Integer> entry : contagem.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                moda = entry.getKey();
            }
        }

        // Se houver empate, retornar a primeira que aparece na lista
        if (moda == null && !previsoes.isEmpty()) {
            moda = previsoes.get(0).getCondicao();
        }

        return moda != null ? moda : "Nublado";
    }
}

