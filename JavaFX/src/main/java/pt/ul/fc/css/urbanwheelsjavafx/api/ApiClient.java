package pt.ul.fc.css.urbanwheelsjavafx.api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.fasterxml.jackson.databind.ObjectMapper;

public class ApiClient {

  private static final String BASE_URL = "http://localhost:8080/api";
  private static final HttpClient client = HttpClient.newHttpClient();
  private static final ObjectMapper mapper = new ObjectMapper();

  public static <T> T get(String path, Class<T> responseType) throws Exception {
    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(BASE_URL + path))
        .GET()
        .build();

    HttpResponse<String> response =
        client.send(request, HttpResponse.BodyHandlers.ofString());
    
    
        String body = response.body();

    if (response.statusCode() >= 400) {
      throw new RuntimeException("HTTP " + response.statusCode() + " -> " + body);
    }
    System.out.println("GET " + path + " -> " + response.statusCode());
    System.out.println(body);
    return mapper.readValue(response.body(), responseType);
  }

  
}
