package tradingia;

import org.junit.jupiter.api.Test;
import tradingia.UI.componentes.TablaActivosPortafolio.ActivoAgregado;
import tradingia.api.PredictionService;
import tradingia.api.PredictionService.Signal;
import tradingia.modelo.Candlestick;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PortfolioAndPredictionTest {

    @Test
    void activoAgregadoSoportaCantidadesFraccionariasSinDivisionPorCero() {
        ActivoAgregado btc = new ActivoAgregado("Bitcoin");
        long fecha = 1700000000000L; // 2023-11-14
        btc.agregarTransaccion(0.005, 40000.0, fecha);
        btc.agregarTransaccion(0.005, 60000.0, fecha);

        assertDoesNotThrow(() -> btc.calcularPL(60000.0, 20.0));
        assertEquals(0.01, btc.getCantidad(), 1e-9);
        assertEquals(12000.0, btc.getValorActualMXN(), 0.01);
        assertEquals(2000.0, btc.getGananciaPerdidaNumericaMXN(), 0.01);
        assertNotEquals("N/A", btc.getFechaPromedioCompra());
        assertTrue(btc.getGananciaPerdidaPorcentaje().contains("+20.00%")
                || btc.getGananciaPerdidaPorcentaje().contains("+20,00%"));
    }

    @Test
    void activoAgregadoCalculaPerdidaCorrectamente() {
        ActivoAgregado eth = new ActivoAgregado("Ethereum");
        eth.agregarTransaccion(1.0, 3000.0, 1700000000000L);
        eth.calcularPL(2400.0, 18.0);

        assertEquals(43200.0, eth.getValorActualMXN(), 0.01);
        assertEquals(-10800.0, eth.getGananciaPerdidaNumericaMXN(), 0.01);
        assertTrue(eth.getGananciaPerdidaMXN().contains("-"));
    }

    @Test
    void predictionServiceEsDeterminista() {
        PredictionService service = new PredictionService();
        List<Candlestick> klines = crearSeriePrecios(
            100, 102, 104, 106, 108, 110, 112, 114, 116, 118,
            120, 122, 124, 126, 128, 130, 132, 134, 136, 138
        );

        Map<Integer, Signal> primera = service.getSignals(klines);
        Map<Integer, Signal> segunda = service.getSignals(klines);
        assertEquals(primera, segunda);
    }

    @Test
    void predictionServiceAplicaCooldownYDevuelveTamanoVisibleExacto() {
        PredictionService service = new PredictionService();

        // Serie con caída fuerte seguida de rebote alcista (70 velas para calentamiento + visibles)
        double[] precios = new double[70];
        for (int i = 0; i < 35; i++) precios[i] = 200.0 - i * 2.5;
        for (int i = 35; i < 70; i++) precios[i] = 115.0 + (i - 35) * 3.0;
        List<Candlestick> klines = crearSeriePrecios(precios);

        List<PredictionService.SignalInfo> visibles = service.analyze(klines, 30);
        assertEquals(30, visibles.size());

        // Verificar que no haya dos BUY consecutivos (cooldown activo)
        for (int i = 1; i < visibles.size(); i++) {
            if (visibles.get(i).getSignal() == Signal.BUY) {
                assertNotEquals(Signal.BUY, visibles.get(i - 1).getSignal());
                assertTrue(visibles.get(i).getConfidence() >= 40);
                assertFalse(visibles.get(i).getReason().isBlank());
            }
        }
    }

    @Test
    void predictionServiceManejaListaVacia() {
        PredictionService service = new PredictionService();
        assertTrue(service.getSignals(List.of()).isEmpty());
        assertTrue(service.getSignals(null).isEmpty());
    }

    private List<Candlestick> crearSeriePrecios(double... precios) {
        List<Candlestick> list = new ArrayList<>();
        for (int i = 0; i < precios.length; i++) {
            Candlestick c = new Candlestick();
            c.setOpenTime(1700000000000L + (i * 60_000L));
            c.setClose(precios[i]);
            list.add(c);
        }
        return list;
    }
}

