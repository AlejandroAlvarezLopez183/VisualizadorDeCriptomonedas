package tradingia.api;

import tradingia.modelo.Candlestick;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Motor de confluencia técnica determinista.
 * Combina EMA 9/21, MACD (12, 26, 9), RSI 14 (con detección de salida de extremos),
 * Bandas de Bollinger (20, 2σ) y confirmación de volumen, con umbral mínimo de
 * confluencia y cooldown anti-ruido para evitar ráfagas repetidas.
 */
public class PredictionService {

    public enum Signal { BUY, SELL, HOLD }

    public static class SignalInfo {
        private final Signal signal;
        private final int confidence;
        private final String reason;

        public SignalInfo(Signal signal, int confidence, String reason) {
            this.signal = signal;
            this.confidence = confidence;
            this.reason = reason;
        }

        public Signal getSignal() { return signal; }
        public int getConfidence() { return confidence; }
        public String getReason() { return reason; }
    }

    private static final int EMA_SHORT = 9;
    private static final int EMA_LONG = 21;
    private static final int MACD_FAST = 12;
    private static final int MACD_SLOW = 26;
    private static final int MACD_SIGNAL = 9;
    private static final int RSI_PERIOD = 14;
    private static final int BB_PERIOD = 20;
    private static final int SCORE_THRESHOLD = 40;
    private static final int COOLDOWN_BARS = 4;

    /**
     * Analiza la serie completa (incluyendo velas de calentamiento) y devuelve
     * las señales correspondientes a las últimas {@code visibleCount} velas.
     */
    public List<SignalInfo> analyze(List<Candlestick> klines, int visibleCount) {
        List<SignalInfo> resultado = new ArrayList<>();
        if (klines == null || klines.isEmpty() || visibleCount <= 0) {
            return resultado;
        }

        int n = klines.size();
        double[] closes = new double[n];
        double[] volumes = new double[n];
        for (int i = 0; i < n; i++) {
            closes[i] = klines.get(i).getClose();
            volumes[i] = klines.get(i).getVolume();
        }

        double[] emaShort = calcularEMA(closes, EMA_SHORT);
        double[] emaLong = calcularEMA(closes, EMA_LONG);
        double[] macdFast = calcularEMA(closes, MACD_FAST);
        double[] macdSlow = calcularEMA(closes, MACD_SLOW);
        double[] macdLine = new double[n];
        for (int i = 0; i < n; i++) {
            macdLine[i] = (Double.isNaN(macdFast[i]) || Double.isNaN(macdSlow[i]))
                    ? Double.NaN
                    : macdFast[i] - macdSlow[i];
        }
        double[] macdSignal = calcularEMA(macdLine, MACD_SIGNAL);
        double[] macdHist = new double[n];
        for (int i = 0; i < n; i++) {
            macdHist[i] = (Double.isNaN(macdLine[i]) || Double.isNaN(macdSignal[i]))
                    ? Double.NaN
                    : macdLine[i] - macdSignal[i];
        }

        double[] rsi = calcularRSI(closes, RSI_PERIOD);
        double[] sma20 = calcularSMA(closes, BB_PERIOD);
        double[] std20 = calcularDesviacion(closes, sma20, BB_PERIOD);
        double[] avgVol20 = calcularSMA(volumes, BB_PERIOD);

        List<SignalInfo> todas = new ArrayList<>(n);
        todas.add(new SignalInfo(Signal.HOLD, 0, "Sin confluencia suficiente"));

        int lastBuyIdx = -COOLDOWN_BARS - 1;
        int lastSellIdx = -COOLDOWN_BARS - 1;

        for (int i = 1; i < n; i++) {
            double score = 0.0;
            List<String> razonesCompra = new ArrayList<>();
            List<String> razonesVenta = new ArrayList<>();

            // 1. EMA 9/21 (cruce de tendencia)
            boolean cruceEma = false;
            if (!Double.isNaN(emaShort[i]) && !Double.isNaN(emaLong[i])
                    && !Double.isNaN(emaShort[i - 1]) && !Double.isNaN(emaLong[i - 1])) {
                if (emaShort[i - 1] <= emaLong[i - 1] && emaShort[i] > emaLong[i]) {
                    score += 40;
                    cruceEma = true;
                    razonesCompra.add("Cruce alcista EMA 9/21");
                } else if (emaShort[i - 1] >= emaLong[i - 1] && emaShort[i] < emaLong[i]) {
                    score -= 40;
                    cruceEma = true;
                    razonesVenta.add("Cruce bajista EMA 9/21");
                }
            }

            // 2. MACD (giro de histograma o aceleración de impulso)
            if (!Double.isNaN(macdHist[i]) && !Double.isNaN(macdHist[i - 1])) {
                if (macdHist[i - 1] <= 0 && macdHist[i] > 0) {
                    score += 32;
                    razonesCompra.add("MACD giro alcista");
                } else if (macdHist[i - 1] >= 0 && macdHist[i] < 0) {
                    score -= 32;
                    razonesVenta.add("MACD giro bajista");
                } else if (macdHist[i] > macdHist[i - 1]) {
                    score += 15;
                    razonesCompra.add("Impulso MACD creciente");
                } else if (macdHist[i] < macdHist[i - 1]) {
                    score -= 15;
                    razonesVenta.add("Impulso MACD decreciente");
                }
            }

            // 3. RSI 14 (salida de extremos o rebote confirmado con acción de precio)
            if (!Double.isNaN(rsi[i]) && !Double.isNaN(rsi[i - 1])) {
                if (rsi[i - 1] < 32.0 && rsi[i] >= 32.0) {
                    score += 32;
                    razonesCompra.add("RSI saliendo de sobreventa");
                } else if (rsi[i - 1] > 68.0 && rsi[i] <= 68.0) {
                    score -= 32;
                    razonesVenta.add("RSI saliendo de sobrecompra");
                } else if (rsi[i] < 28.0 && closes[i] > closes[i - 1]) {
                    score += 24;
                    razonesCompra.add("Rebote en sobreventa RSI");
                } else if (rsi[i] > 72.0 && closes[i] < closes[i - 1]) {
                    score -= 24;
                    razonesVenta.add("Giro en sobrecompra RSI");
                }
            }

            // 4. Bandas de Bollinger (20, 2σ) con confirmación de dirección
            if (!Double.isNaN(sma20[i]) && !Double.isNaN(std20[i]) && std20[i] > 0) {
                double lower = sma20[i] - 2.0 * std20[i];
                double upper = sma20[i] + 2.0 * std20[i];
                if (closes[i] <= lower && closes[i] >= closes[i - 1]) {
                    score += 20;
                    razonesCompra.add("Soporte Bollinger inferior");
                } else if (closes[i] >= upper && closes[i] <= closes[i - 1]) {
                    score -= 20;
                    razonesVenta.add("Resistencia Bollinger superior");
                }
            }

            // 5. Alineación con tendencia EMA si no hubo cruce directo ni señal fuerte en contra
            if (!cruceEma && !Double.isNaN(emaShort[i]) && !Double.isNaN(emaLong[i])) {
                if (score > 0 && emaShort[i] > emaLong[i]) {
                    score += 10;
                    razonesCompra.add("Tendencia EMA alcista");
                } else if (score < 0 && emaShort[i] < emaLong[i]) {
                    score -= 10;
                    razonesVenta.add("Tendencia EMA bajista");
                }
            }

            // 6. Confirmación de volumen
            boolean volumenAlto = !Double.isNaN(avgVol20[i]) && avgVol20[i] > 0
                    && volumes[i] >= avgVol20[i] * 1.20;
            if (volumenAlto && Math.abs(score) >= 25) {
                score += (score > 0 ? 12 : -12);
                if (score > 0) razonesCompra.add("Volumen alto");
                else razonesVenta.add("Volumen alto");
            }

            // 7. Filtro anti-lateralidad: evita señales cuando el mercado está prácticamente plano
            boolean mercadoPlano = !Double.isNaN(sma20[i]) && !Double.isNaN(std20[i])
                    && sma20[i] > 0 && (std20[i] / sma20[i]) < 0.0008;

            int confianza = (int) Math.min(99, Math.round(Math.abs(score)));

            if (!mercadoPlano && score >= SCORE_THRESHOLD && (i - lastBuyIdx) > COOLDOWN_BARS) {
                lastBuyIdx = i;
                String motivo = razonesCompra.isEmpty()
                        ? "Confluencia técnica alcista"
                        : String.join(" • ", razonesCompra);
                todas.add(new SignalInfo(Signal.BUY, confianza, motivo));
            } else if (!mercadoPlano && score <= -SCORE_THRESHOLD && (i - lastSellIdx) > COOLDOWN_BARS) {
                lastSellIdx = i;
                String motivo = razonesVenta.isEmpty()
                        ? "Confluencia técnica bajista"
                        : String.join(" • ", razonesVenta);
                todas.add(new SignalInfo(Signal.SELL, confianza, motivo));
            } else {
                todas.add(new SignalInfo(Signal.HOLD, confianza, "Sin confluencia suficiente"));
            }
        }

        int start = Math.max(0, n - visibleCount);
        for (int i = start; i < n; i++) {
            resultado.add(todas.get(i));
        }
        return resultado;
    }

    public Map<Integer, Signal> getSignals(List<Candlestick> klines) {
        Map<Integer, Signal> signals = new HashMap<>();
        if (klines == null || klines.isEmpty()) {
            return signals;
        }
        List<SignalInfo> infos = analyze(klines, klines.size());
        for (int i = 0; i < infos.size(); i++) {
            signals.put(i, infos.get(i).getSignal());
        }
        return signals;
    }

    public double[] calcularSMA(double[] valores, int periodo) {
        double[] sma = new double[valores.length];
        double suma = 0.0;
        for (int i = 0; i < valores.length; i++) {
            suma += valores[i];
            if (i >= periodo) {
                suma -= valores[i - periodo];
            }
            sma[i] = (i >= periodo - 1) ? (suma / periodo) : Double.NaN;
        }
        return sma;
    }

    public double[] calcularEMA(double[] valores, int periodo) {
        double[] ema = new double[valores.length];
        for (int i = 0; i < valores.length; i++) {
            ema[i] = Double.NaN;
        }
        if (valores.length < periodo) return ema;

        int primerValido = 0;
        while (primerValido < valores.length && Double.isNaN(valores[primerValido])) {
            primerValido++;
        }
        if (primerValido + periodo > valores.length) return ema;

        double suma = 0.0;
        for (int i = primerValido; i < primerValido + periodo; i++) {
            suma += valores[i];
        }
        double k = 2.0 / (periodo + 1.0);
        int idxInicial = primerValido + periodo - 1;
        ema[idxInicial] = suma / periodo;

        for (int i = idxInicial + 1; i < valores.length; i++) {
            ema[i] = (valores[i] - ema[i - 1]) * k + ema[i - 1];
        }
        return ema;
    }

    private double[] calcularDesviacion(double[] valores, double[] sma, int periodo) {
        double[] std = new double[valores.length];
        for (int i = 0; i < valores.length; i++) {
            if (i < periodo - 1 || Double.isNaN(sma[i])) {
                std[i] = Double.NaN;
                continue;
            }
            double sumSq = 0.0;
            for (int j = i - periodo + 1; j <= i; j++) {
                double diff = valores[j] - sma[i];
                sumSq += diff * diff;
            }
            std[i] = Math.sqrt(sumSq / periodo);
        }
        return std;
    }

    public double[] calcularRSI(double[] precios, int periodo) {
        double[] rsi = new double[precios.length];
        for (int i = 0; i < precios.length; i++) {
            rsi[i] = Double.NaN;
        }
        if (precios.length <= periodo) {
            return rsi;
        }

        double gananciaProm = 0.0;
        double perdidaProm = 0.0;
        for (int i = 1; i <= periodo; i++) {
            double diff = precios[i] - precios[i - 1];
            if (diff > 0) gananciaProm += diff;
            else perdidaProm += -diff;
        }
        gananciaProm /= periodo;
        perdidaProm /= periodo;

        rsi[periodo] = calcularValorRSI(gananciaProm, perdidaProm);

        for (int i = periodo + 1; i < precios.length; i++) {
            double diff = precios[i] - precios[i - 1];
            double ganancia = Math.max(diff, 0.0);
            double perdida = Math.max(-diff, 0.0);
            gananciaProm = ((gananciaProm * (periodo - 1)) + ganancia) / periodo;
            perdidaProm = ((perdidaProm * (periodo - 1)) + perdida) / periodo;
            rsi[i] = calcularValorRSI(gananciaProm, perdidaProm);
        }

        return rsi;
    }

    private double calcularValorRSI(double gananciaProm, double perdidaProm) {
        if (perdidaProm == 0.0) {
            return gananciaProm == 0.0 ? 50.0 : 100.0;
        }
        double rs = gananciaProm / perdidaProm;
        return 100.0 - (100.0 / (1.0 + rs));
    }
}