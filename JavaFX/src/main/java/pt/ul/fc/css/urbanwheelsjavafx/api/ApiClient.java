package pt.ul.fc.css.urbanwheelsjavafx.api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.HashMap;
import java.util.Map;

import pt.ul.fc.css.urbanwheelsjavafx.dto.*;

public class ApiClient {

  private static final String BASE_URL = "http://localhost:8080/api";
  private static final HttpClient client = HttpClient.newHttpClient();
  private static final ObjectMapper mapper = new ObjectMapper()
      .registerModule(new JavaTimeModule())
      .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

  // metodos genéricos HTTP
  private static <Response> Response get(String path, Class<Response> responseType) throws Exception {
    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(BASE_URL + path))
        .GET()
        .build();

    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() >= 400) {
      String errorBody = response.body();
      if (errorBody != null && !errorBody.isEmpty()) {
        // Tentar fazer parse como ErrorResponse
        try {
          com.fasterxml.jackson.databind.JsonNode errorNode = mapper.readTree(errorBody);
          String errorMessage = errorNode.has("message") ? errorNode.get("message").asText() : errorBody;
          throw new RuntimeException("Erro HTTP " + response.statusCode() + ": " + errorMessage);
        } catch (Exception e) {
          // Se não conseguir fazer parse, usar o corpo diretamente
          throw new RuntimeException("Erro HTTP " + response.statusCode() + ": " + errorBody);
        }
      } else {
        throw new RuntimeException("Erro HTTP " + response.statusCode());
      }
    }

    String responseBody = response.body();
    if (responseBody == null || responseBody.trim().isEmpty()) {
      throw new RuntimeException("Resposta vazia do servidor");
    }

    try {
      return mapper.readValue(responseBody, responseType);
    } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
      // Se não conseguir fazer parse como JSON, pode ser uma string de erro
      // Tentar extrair mensagem do JSON se for um ErrorResponse
      try {
        com.fasterxml.jackson.databind.JsonNode jsonNode = mapper.readTree(responseBody);
        if (jsonNode.has("message")) {
          String errorMessage = jsonNode.get("message").asText();
          throw new RuntimeException("Erro: " + errorMessage);
        }
      } catch (Exception ex) {
        // Se não conseguir, usar mensagem original
      }
      throw new RuntimeException("Erro ao processar resposta JSON: " + e.getMessage() + ". Resposta: " + 
                                 (responseBody.length() > 200 ? responseBody.substring(0, 200) + "..." : responseBody));
    }
  }

  private static <Response> Response post(String path, Object body, Class<Response> responseType) throws Exception {
    String json = mapper.writeValueAsString(body);

    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(BASE_URL + path))
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString(json))
        .build();

    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() >= 400) {
      throw new RuntimeException(response.body());
    }

    if (responseType == Void.class || response.body() == null || response.body().isBlank()) {
      return null;
    }
    return mapper.readValue(response.body(), responseType);
  }

  // Métodos específicos da API

  // ----------------- ESTAÇÕES -----------------
  public static EstacaoDto[] listarEstacoes() throws Exception {
    return get("/estacoes", EstacaoDto[].class);
  }

  public static EstacaoDto getEstacaoById(Long id) throws Exception {
        return get("/estacoes/" + id, EstacaoDto.class);
    }

  // ----------------- BICICLETAS -----------------
  public static BicicletaDto getBicicletaById(Long id) throws Exception {
    return get("/bicicletas/" + id, BicicletaDto.class);
  }
  
  // ----------------- RESERVAS -----------------
  public static ReservaDto reservarBicicleta(Long clienteId, Long bicicletaId, Long estacaoId) throws Exception {
      String path = String.format("/viagens/reservar?clienteId=%d&bicicletaId=%d&estacaoId=%d",
                                clienteId, bicicletaId, estacaoId);

      HttpRequest request = HttpRequest.newBuilder()
          .uri(URI.create(BASE_URL + path))
          .POST(HttpRequest.BodyPublishers.noBody()) // sem body
          .build();

      HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

      if (response.statusCode() >= 400) {
          throw new RuntimeException(response.body());
      }

      return mapper.readValue(response.body(), ReservaDto.class);
    }

  public static void cancelarReserva(Long clienteId) throws Exception {
      String path = String.format("/viagens/cancelar-reserva?clienteId=%d", clienteId);

      HttpRequest request = HttpRequest.newBuilder()
          .uri(URI.create(BASE_URL + path))
          .POST(HttpRequest.BodyPublishers.noBody())
          .build();

      HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

      if (response.statusCode() >= 400) {
          throw new RuntimeException(response.body());
      }
  }


  // ----------------- LEVANTAR / ENTREGAR -----------------
  public static ViagemDto levantarBicicleta(Long clienteId, Long bicicletaId, Long estacaoId) throws Exception {
      String path = String.format("/viagens/levantar?clienteId=%d&bicicletaId=%d&estacaoId=%d",
                                  clienteId, bicicletaId, estacaoId);

      HttpRequest request = HttpRequest.newBuilder()
          .uri(URI.create(BASE_URL + path))
          .POST(HttpRequest.BodyPublishers.noBody())
          .build();

      HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

      if (response.statusCode() >= 400) {
          throw new RuntimeException(response.body());
      }

      return mapper.readValue(response.body(), ViagemDto.class);
  }

  public static ViagemDto entregarBicicleta(Long clienteId, Long estacaoDestinoId) throws Exception {
      String path = String.format("/viagens/entregar?clienteId=%d&estacaoDestinoId=%d",
                                  clienteId, estacaoDestinoId);

      HttpRequest request = HttpRequest.newBuilder()
          .uri(URI.create(BASE_URL + path))
          .POST(HttpRequest.BodyPublishers.noBody())
          .build();

      HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

      if (response.statusCode() >= 400) {
          throw new RuntimeException(response.body());
      }

      return mapper.readValue(response.body(), ViagemDto.class);
  }

  // ----------------- CONSULTAS CLIENTE -----------------
  public static ReservaDto getReservaAtiva(Long clienteId) throws Exception {
    HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + "/viagens/reservas/ativa?clienteId=" + clienteId))
            .GET()
            .build();

    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() >= 400) {
        throw new RuntimeException(response.body());
    }

    if (response.body() == null || response.body().isBlank()) {
        return null; // Retorna null se não houver reserva
    }

    return mapper.readValue(response.body(), ReservaDto.class);
  }


  public static ViagemDto[] getViagensAtivas(Long clienteId) throws Exception {
      // GET /viagens/ativas?clienteId=X
      return get("/viagens/viagens/ativas?clienteId=" + clienteId, ViagemDto[].class);
  }
 
  public static ClienteDto getClienteById(Long id) throws Exception {
    return get("/utilizadores/clientes/" + id, ClienteDto.class);
  }

  // ----------------- LOGIN -----------------
  public static ClienteDto loginCliente(String email) throws Exception {
    String path = "/utilizadores/clientes/login?email=" + java.net.URLEncoder.encode(email, "UTF-8");
    
    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(BASE_URL + path))
        .POST(HttpRequest.BodyPublishers.noBody())
        .build();

    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() >= 400) {
        throw new RuntimeException(response.body());
    }

    return mapper.readValue(response.body(), ClienteDto.class);
  }

  // ----------------- VIAGENS -----------------
  public static ViagemDto[] getViagensPorCliente(Long clienteId) throws Exception {
    return get("/viagens/cliente/" + clienteId, ViagemDto[].class);
  }

  // ----------------- WEATHERWISE -----------------
  public static PrevisaoDto getPrevisao(double latitude, double longitude) throws Exception {
    // Garantir que as coordenadas estão no formato correto (6 casas decimais)
    double lat = Math.round(latitude * 1000000.0) / 1000000.0;
    double lon = Math.round(longitude * 1000000.0) / 1000000.0;
    
    // Usar Locale.US para garantir ponto decimal
    String path = String.format(java.util.Locale.US, "/weatherwise/previsao?latitude=%.6f&longitude=%.6f", lat, lon);
    try {
      return get(path, PrevisaoDto.class);
    } catch (Exception e) {
      // Melhorar mensagem de erro para incluir coordenadas
      String errorMsg = e.getMessage();
      if (errorMsg != null && errorMsg.contains("message")) {
        // Tentar extrair mensagem do JSON
        try {
          int startIdx = errorMsg.indexOf("\"message\":\"") + 11;
          int endIdx = errorMsg.indexOf("\"", startIdx);
          if (endIdx > startIdx) {
            errorMsg = errorMsg.substring(startIdx, endIdx);
          }
        } catch (Exception ex) {
          // Manter mensagem original
        }
      }
      throw new Exception("Erro ao obter previsão para coordenadas (" + lat + ", " + lon + "): " + errorMsg, e);
    }
  }

}
