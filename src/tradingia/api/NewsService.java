package tradingia.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import tradingia.modelo.Articulo;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

public class NewsService {
    private final OkHttpClient httpClient = new OkHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String apiKey;

    public NewsService() {
        // Leemos la variable directamente del entorno de ejecución de IntelliJ
        this.apiKey = System.getenv("NEWS_API_KEY");
    }

    public List<Articulo> getCryptoNews() {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            System.err.println("*************************************************************");
            System.err.println("ERROR: NEWS_API_KEY no configurada en IntelliJ.");
            System.err.println("Ve a 'Edit Configurations...' > 'Environment variables'.");
            System.err.println("*************************************************************");
            return Collections.emptyList();
        }

        // Buscamos noticias con palabras clave relevantes en español
        String url = "https://newsapi.org/v2/everything?q=criptomoneda OR bitcoin OR ethereum&sortBy=publishedAt&language=es";

        Request request = new Request.Builder()
                .url(url)
                // NewsAPI usa un encabezado 'X-Api-Key' o 'Authorization'. Usaremos este por consistencia.
                .addHeader("X-Api-Key", apiKey)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                System.err.println("Error de NewsAPI: " + response.body().string());
                throw new IOException("Código inesperado " + response);
            }

            String responseBody = response.body().string();
            JsonNode root = objectMapper.readTree(responseBody);

            // La API devuelve los artículos dentro de un campo "articles"
            return objectMapper.convertValue(root.get("articles"), new com.fasterxml.jackson.core.type.TypeReference<List<Articulo>>() {});

        } catch (IOException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}