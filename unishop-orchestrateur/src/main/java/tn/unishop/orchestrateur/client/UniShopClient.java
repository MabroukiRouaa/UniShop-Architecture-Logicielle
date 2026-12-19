package tn.unishop.orchestrateur.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** Client HTTP du service UniShop : seul point de contact avec l'API REST (couplage faible). */
@Component
public class UniShopClient {

    public record Reponse(int status, JsonNode body) {}

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3)).build();
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${unishop.api.base-url}")
    private String baseUrl;

    public Reponse get(String path) {
        return envoyer(HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(5)).GET().build());
    }

    public Reponse post(String path, Object corps) {
        try {
            String json = mapper.writeValueAsString(corps);
            return envoyer(HttpRequest.newBuilder(URI.create(baseUrl + path))
                    .timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8)).build());
        } catch (Exception e) {
            throw new IllegalStateException("Appel UniShop impossible : " + e.getMessage(), e);
        }
    }

    private Reponse envoyer(HttpRequest requete) {
        try {
            HttpResponse<String> r = http.send(requete, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            JsonNode corps = r.body() == null || r.body().isBlank() ? null : mapper.readTree(r.body());
            return new Reponse(r.statusCode(), corps);
        } catch (Exception e) {
            // UniShop injoignable : l'exception remonte et Camunda cree un "incident" visible dans Cockpit
            throw new IllegalStateException("Service UniShop injoignable : " + e.getMessage(), e);
        }
    }
}
