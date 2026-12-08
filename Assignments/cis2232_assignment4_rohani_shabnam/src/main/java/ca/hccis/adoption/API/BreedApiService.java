package ca.hccis.adoption.API;

import ca.hccis.adoption.entity.Breed;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

@Service
public class BreedApiService {

    @Value("${thedogapi.base-url}") private String baseUrl;
    @Value("${thedogapi.key}")      private String apiKey;

    private final HttpClient client = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    public List<Breed> getBreeds() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/breeds"))
                .header("x-api-key", apiKey)
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("API returned status " + response.statusCode());
        }
        return gson.fromJson(response.body(), new TypeToken<List<Breed>>() {}.getType());
    }
}
