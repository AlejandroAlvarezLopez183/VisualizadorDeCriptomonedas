package tradingia.api;

import com.binance.connector.client.impl.SpotClientImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import tradingia.modelo.Candlestick;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BinanceService {

    public static class Ticker24h {
        private final String symbol;
        private final double lastPrice;
        private final double priceChangePercent;
        private final double highPrice;
        private final double lowPrice;
        private final double quoteVolume;

        public Ticker24h(String symbol, double lastPrice, double priceChangePercent,
                         double highPrice, double lowPrice, double quoteVolume) {
            this.symbol = symbol;
            this.lastPrice = lastPrice;
            this.priceChangePercent = priceChangePercent;
            this.highPrice = highPrice;
            this.lowPrice = lowPrice;
            this.quoteVolume = quoteVolume;
        }

        public String getSymbol() { return symbol; }
        public double getLastPrice() { return lastPrice; }
        public double getPriceChangePercent() { return priceChangePercent; }
        public double getHighPrice() { return highPrice; }
        public double getLowPrice() { return lowPrice; }
        public double getQuoteVolume() { return quoteVolume; }
    }

    private final SpotClientImpl client = new SpotClientImpl();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(Duration.ofSeconds(6))
            .readTimeout(Duration.ofSeconds(8))
            .build();

    public Ticker24h getTicker24h(String symbol) {
        LinkedHashMap<String, Object> params = new LinkedHashMap<>();
        params.put("symbol", symbol);
        try {
            String result = client.createMarket().ticker24H(params);
            JsonNode node = objectMapper.readTree(result);
            return mapTickerNode(node, symbol);
        } catch (Exception e) {
            System.err.println("Error al obtener ticker 24h de " + symbol + ": " + e.getMessage());
            return null;
        }
    }

    /**
     * Obtiene estadísticas 24h de múltiples símbolos en una sola petición HTTP a Binance.
     */
    public Map<String, Ticker24h> getTickers24h(List<String> symbols) {
        Map<String, Ticker24h> resultMap = new HashMap<>();
        if (symbols == null || symbols.isEmpty()) {
            return resultMap;
        }

        String jsonArray = symbols.stream()
                .distinct()
                .map(s -> "\"" + s.trim().toUpperCase() + "\"")
                .collect(Collectors.joining(",", "[", "]"));
        String encoded = URLEncoder.encode(jsonArray, StandardCharsets.UTF_8);
        String url = "https://api.binance.com/api/v3/ticker/24hr?symbols=" + encoded;

        Request request = new Request.Builder().url(url).build();
        try (Response response = httpClient.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                JsonNode root = objectMapper.readTree(response.body().string());
                if (root.isArray()) {
                    for (JsonNode node : root) {
                        String sym = node.path("symbol").asText("");
                        if (!sym.isEmpty()) {
                            resultMap.put(sym, mapTickerNode(node, sym));
                        }
                    }
                }
                return resultMap;
            }
        } catch (Exception e) {
            System.err.println("Error en batch ticker 24h (usando fallback individual): " + e.getMessage());
        }

        // Fallback si algún símbolo inválido rompió el batch completo
        for (String sym : symbols) {
            Ticker24h t = getTicker24h(sym);
            if (t != null) {
                resultMap.put(sym, t);
            }
        }
        return resultMap;
    }

    private Ticker24h mapTickerNode(JsonNode node, String fallbackSymbol) {
        String sym = node.path("symbol").asText(fallbackSymbol);
        double price = node.path("lastPrice").asDouble(0.0);
        double changePct = node.path("priceChangePercent").asDouble(0.0);
        double high = node.path("highPrice").asDouble(0.0);
        double low = node.path("lowPrice").asDouble(0.0);
        double quoteVol = node.path("quoteVolume").asDouble(0.0);
        return new Ticker24h(sym, price, changePct, high, low, quoteVol);
    }

    public List<Candlestick> getKlines(String symbol, String interval, int limit) {
        LinkedHashMap<String, Object> params = new LinkedHashMap<>();
        params.put("symbol", symbol);
        params.put("interval", interval);
        params.put("limit", limit);

        try {
            String result = client.createMarket().klines(params);
            List<List<Object>> rawData = objectMapper.readValue(result, new TypeReference<>() {});

            List<Candlestick> candlesticks = new ArrayList<>();
            for (List<Object> klineData : rawData) {
                candlesticks.add(mapToCandlestick(klineData));
            }
            return candlesticks;

        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    private Candlestick mapToCandlestick(List<Object> data) {
        Candlestick candle = new Candlestick();
        candle.setOpenTime(Long.parseLong(data.get(0).toString()));
        candle.setOpen(Double.parseDouble(data.get(1).toString()));
        candle.setHigh(Double.parseDouble(data.get(2).toString()));
        candle.setLow(Double.parseDouble(data.get(3).toString()));
        candle.setClose(Double.parseDouble(data.get(4).toString()));
        candle.setVolume(Double.parseDouble(data.get(5).toString()));
        candle.setCloseTime(Long.parseLong(data.get(6).toString()));
        return candle;
    }
}