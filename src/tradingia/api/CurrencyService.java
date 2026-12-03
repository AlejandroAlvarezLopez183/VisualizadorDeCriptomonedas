package tradingia.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

public class CurrencyService {
    private static final double FALLBACK_USD_MXN = 17.50;
    private static final long CACHE_TTL_MS = TimeUnit.HOURS.toMillis(1);
    private static final String API_URL = "https://open.er-api.com/v6/latest/USD";

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(Duration.ofSeconds(5))
            .readTimeout(Duration.ofSeconds(5))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private volatile double cachedRate = -1;
    private volatile long lastFetchTime = 0;

    public double getUsdToMxnRate() {
        long now = System.currentTimeMillis();
        if (cachedRate > 0 && (now - lastFetchTime) < CACHE_TTL_MS) {
            return cachedRate;
        }

        Request request = new Request.Builder().url(API_URL).build();
        try (Response response = httpClient.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                JsonNode root = objectMapper.readTree(response.body().string());
                JsonNode mxnNode = root.path("rates").path("MXN");
                if (mxnNode.isNumber() && mxnNode.asDouble() > 0) {
                    cachedRate = mxnNode.asDouble();
                    lastFetchTime = now;
                    return cachedRate;
                }
            }
        } catch (IOException e) {
            System.err.println("No se pudo obtener tasa USD/MXN en vivo, usando respaldo: " + e.getMessage());
        }

        return cachedRate > 0 ? cachedRate : FALLBACK_USD_MXN;
    }
}