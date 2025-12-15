package pt.ul.fc.css.urbanwheels.weatherwise.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.ul.fc.css.urbanwheels.weatherwise.dto.PrevisaoDto;
import pt.ul.fc.css.urbanwheels.weatherwise.service.WeatherWiseService;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/weatherwise")
public class WeatherWiseController {

    @Autowired
    private WeatherWiseService weatherWiseService;

    /**
     * Endpoint REST para obter previsão do tempo por localização e data.
     * GET /api/weatherwise/previsao?latitude={lat}&longitude={lon}&data={data}
     */
    @GetMapping("/previsao")
    public ResponseEntity<PrevisaoDto> getPrevisao(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        
        // Se data não fornecida, usar data atual
        if (data == null) {
            data = LocalDate.now();
        }

        // Validar coordenadas
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Latitude deve estar entre -90 e 90");
        }
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Longitude deve estar entre -180 e 180");
        }

        // O GlobalExceptionHandler vai capturar ApplicationException e outras exceções
        try {
            PrevisaoDto previsao = weatherWiseService.getPrevisaoPorLocalizacaoEData(latitude, longitude, data);
            return ResponseEntity.ok(previsao);
        } catch (pt.ul.fc.css.urbanwheels.weatherwise.business.exception.ApplicationException e) {
            // Será tratado pelo GlobalExceptionHandler, mas precisamos declarar aqui
            throw new IllegalArgumentException(e.getMessage());
        }
    }

    /**
     * Endpoint de teste para verificar se o weatherwise está funcionando
     * GET /api/weatherwise/test
     */
    @GetMapping("/test")
    public ResponseEntity<?> test() {
        try {
            // Testar com coordenadas conhecidas
            PrevisaoDto previsao = weatherWiseService.getPrevisaoPorLocalizacaoEData(10.0, 10.0, LocalDate.now());
            return ResponseEntity.ok("WeatherWise está funcionando! Previsão: " + previsao.getCondicao() + ", " + previsao.getTemperatura() + "°C");
        } catch (Exception e) {
            return ResponseEntity.ok("Erro no teste: " + e.getMessage());
        }
    }
}

