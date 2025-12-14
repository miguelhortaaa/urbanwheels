package pt.ul.fc.css.urbanwheelsjavafx.api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;

import pt.ul.fc.css.urbanwheelsjavafx.dto.*;

public class ApiClient {

  private static final String BASE_URL = "http://localhost:8080/api";
  private static final HttpClient client = HttpClient.newHttpClient();
  private static final ObjectMapper mapper = new ObjectMapper();

  // metodos genéricos HTTP
  private static <Response> Response get(String path, Class<Response> responseType) throws Exception {
    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(BASE_URL + path))
        .GET()
        .build();

    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() >= 400) {
      throw new RuntimeException(response.body());
    }

    return mapper.readValue(response.body(), responseType);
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

}
