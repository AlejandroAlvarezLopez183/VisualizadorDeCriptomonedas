package tradingia.api;

import com.binance.connector.client.impl.SpotClientImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import tradingia.modelo.Candlestick;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class BinanceService {

    private final SpotClientImpl client = new SpotClientImpl();
    private final ObjectMapper objectMapper = new ObjectMapper();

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