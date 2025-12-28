package com.literbooks.book.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.literbooks.book.exception.ApiClientException;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Component
public class ConsumeAPI {

    private final String baseUrl;
    private final HttpClient httpClient;

    public ConsumeAPI() {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        this.baseUrl = dotenv.get("URL_API");
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public JsonObject fetchAsObject(String endpoint) {
        String responseBody = performRequest(endpoint);
        JsonElement jsonElement = JsonParser.parseString(responseBody);
        if (!jsonElement.isJsonObject()) {
            throw new ApiClientException("The response is not a valid JSON object");
        }

         return jsonElement.getAsJsonObject();
    }

    public JsonArray fetchResultsAsArray(String endpoint) {
        JsonObject root = fetchAsObject(endpoint);
        JsonElement results = root.get("results");
        if (results == null || results.isJsonNull()) {
            return new JsonArray();
        }
        if (!results.isJsonArray()) {
            throw new ApiClientException("The 'results' field is not a JSON array");
        }
        return results.getAsJsonArray();
    }

    private String performRequest(String endpoint) {
        try {
            String url = baseUrl + (endpoint.startsWith("/") ? endpoint : "/" + endpoint);
            URI uri = URI.create(url);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new ApiClientException(
                        "API returned HTTP code" + response.statusCode() + ": " + response.body());
            }

            return response.body();
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiClientException("Error communicating with the API: " + e.getMessage(), e);
        }
    }
}