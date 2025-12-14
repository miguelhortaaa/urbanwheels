package pt.ul.fc.css.urbanwheelsjavafx.api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.fasterxml.jackson.databind.ObjectMapper;

import pt.ul.fc.css.urbanwheelsjavafx.dto.EstacaoDto;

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

  public static EstacaoDto[] listarEstacoes() throws Exception {
    return get("/estacoes", EstacaoDto[].class);
  }

 
}
