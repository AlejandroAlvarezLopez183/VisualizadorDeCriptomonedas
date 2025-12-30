package tradingia.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient; // <-- Usamos la nueva librería
import okhttp3.Request;
import okhttp3.Response;
import tradingia.modelo.Moneda;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class SupabaseService {
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String supabaseUrl;
    private final String supabaseKey;

    public SupabaseService() {
        this.supabaseUrl = System.getenv("SUPABASE_URL");
        this.supabaseKey = System.getenv("SUPABASE_KEY");
        this.httpClient = new OkHttpClient(); // Creamos un cliente HTTP simple
    }

    public List<Moneda> getMonedas() {
        if (supabaseUrl == null || supabaseKey == null) {
            System.err.println("Error: No se encontraron las variables en el archivo .env");
            return new ArrayList<>();
        }

        // 1. Construimos la URL de la API a mano
        // ?select=* le dice a Supabase que nos de todas las columnas de la tabla "monedas"
        String url = supabaseUrl + "/rest/v1/criptos?select=*";

        // 2. Creamos la petición, añadiendo las cabeceras de autenticación que Supabase requiere
        Request request = new Request.Builder()
                .url(url)
                .addHeader("apikey", supabaseKey) // La clave API pública
                .addHeader("Authorization", "Bearer " + supabaseKey)
                .build();

        // 3. Ejecutamos la llamada a la red
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                // Si la respuesta no es exitosa (ej. error 404, 500), lo imprimimos
                throw new IOException("Código inesperado " + response);
            }

            // Obtenemos el cuerpo de la respuesta como texto (que es JSON)
            String responseBody = response.body().string();

            // Usamos Jackson para convertir el texto JSON en nuestra lista de objetos Moneda
            return objectMapper.readValue(responseBody, new TypeReference<>() {});

        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}