package tradingia.api;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class PredictionService {

    public enum Signal { BUY, SELL, HOLD }
    private final Random random = new Random();

    /**
     * Simula la generación de señales de trading para un conjunto de datos.
     * @param dataPointsCount El número de puntos de datos en el gráfico.
     * @return Un Mapa donde la clave es el índice del punto de datos y el valor es la señal.
     */
    public Map<Integer, Signal> getSignals(int dataPointsCount) {
        Map<Integer, Signal> signals = new HashMap<>();
        for (int i = 0; i < dataPointsCount; i++) {
            int chance = random.nextInt(100); // Un número aleatorio entre 0 y 99
            if (chance < 5) { // 5% de probabilidad de señal de compra
                signals.put(i, Signal.BUY);
            } else if (chance < 10) { // 5% de probabilidad de señal de venta
                signals.put(i, Signal.SELL);
            } else {
                signals.put(i, Signal.HOLD);
            }
        }
        return signals;
    }
}