package tradingia.UI.componentes;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import tradingia.UI.Estilos;
import tradingia.UI.MenuPrincipal;
import tradingia.api.AppContext;
import tradingia.api.BinanceService;
import tradingia.modelo.Moneda;
import tradingia.modelo.Transaccion;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class VistaHome {
    private final ScrollPane view;
    private final AppContext appContext;
    private final PanelMetricas panelMetricas;
    private final PanelWatchlist panelWatchlist;
    private final PanelPortafolio panelPortafolio;
    private final PanelMovers panelMovers;
    private Task<DatosHome> cargaActual;

    private static class DatosHome {
        double valorTotalMXN;
        double gananciaTotalMXN;
        double pctPL;
        double tasaUsdMxn;
        String mejorActivo24h;
        double mejorCambio24h;
        List<PanelWatchlist.Activo> watchlist = new ArrayList<>();
        List<PanelMovers.Mover> movers = new ArrayList<>();
        Map<String, Double> distribucionPortafolio = new LinkedHashMap<>();
    }

    public VistaHome(MenuPrincipal menuPrincipal, AppContext appContext) {
        this.appContext = appContext;

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(24));
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setStyle("-fx-background-color: " + Estilos.BG_DARK + ";");

        panelMetricas = new PanelMetricas();
        panelWatchlist = new PanelWatchlist(menuPrincipal::mostrarVistaDetalle);
        panelPortafolio = new PanelPortafolio();
        panelMovers = new PanelMovers(menuPrincipal::mostrarVistaDetalle);

        grid.add(panelMetricas.getView(), 0, 0, 2, 1);
        grid.add(panelWatchlist.getView(), 0, 1);
        grid.add(panelPortafolio.getView(), 1, 1);
        grid.add(panelMovers.getView(), 1, 2);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(65);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(35);
        grid.getColumnConstraints().addAll(col1, col2);

        GridPane.setVgrow(panelWatchlist.getView(), Priority.ALWAYS);

        view = new ScrollPane(grid);
        view.setFitToWidth(true);
        view.setStyle(Estilos.STYLE_SCROLL);

        cargarDatosAsync();
    }

    private void cargarDatosAsync() {
        Task<DatosHome> task = new Task<>() {
            @Override
            protected DatosHome call() {
                DatosHome datos = new DatosHome();
                BinanceService binance = appContext.getBinanceService();
                datos.tasaUsdMxn = appContext.getCurrencyService().getUsdToMxnRate();

                // 1. Cargar catálogo, favoritas y transacciones desde SQLite
                List<Moneda> todas = appContext.getDatabaseService().cargarMonedas();
                List<Moneda> favoritas = appContext.getDatabaseService().cargarFavoritas();
                if (favoritas.isEmpty() && !todas.isEmpty()) {
                    favoritas = todas.subList(0, Math.min(5, todas.size()));
                }
                List<Transaccion> txs = appContext.getDatabaseService().cargarTransacciones();

                // 2. Reunir todos los símbolos y pedir tickers 24h en UNA SOLA llamada batch
                Set<String> symbolsToFetch = new LinkedHashSet<>();
                for (Moneda m : todas) symbolsToFetch.add(m.getApiSymbol());
                for (Transaccion tx : txs) symbolsToFetch.add(tx.getApiSymbol());

                if (isCancelled()) return datos;
                Map<String, BinanceService.Ticker24h> tickers = binance.getTickers24h(new ArrayList<>(symbolsToFetch));

                // 3. Watchlist desde favoritas
                for (Moneda fav : favoritas) {
                    BinanceService.Ticker24h ticker = tickers.get(fav.getApiSymbol());
                    if (ticker != null) {
                        datos.watchlist.add(new PanelWatchlist.Activo(
                            fav.getNombre(), fav.getApiSymbol(),
                            ticker.getLastPrice(), ticker.getPriceChangePercent()
                        ));
                    }
                }

                // 4. Movers y mejor activo 24h desde todo el catálogo
                List<PanelMovers.Mover> todosMovers = new ArrayList<>();
                for (Moneda m : todas) {
                    BinanceService.Ticker24h ticker = tickers.get(m.getApiSymbol());
                    if (ticker != null) {
                        todosMovers.add(new PanelMovers.Mover(
                            m.getNombre(), m.getApiSymbol(),
                            ticker.getLastPrice(), ticker.getPriceChangePercent()
                        ));
                        if (datos.mejorActivo24h == null || ticker.getPriceChangePercent() > datos.mejorCambio24h) {
                            datos.mejorActivo24h = m.getNombre();
                            datos.mejorCambio24h = ticker.getPriceChangePercent();
                        }
                    }
                }
                todosMovers.sort(Comparator.comparingDouble((PanelMovers.Mover m) -> Math.abs(m.cambio24h)).reversed());
                datos.movers = todosMovers.subList(0, Math.min(4, todosMovers.size()));

                // 5. Portafolio real
                Map<String, Double> cantidadPorSimbolo = new HashMap<>();
                Map<String, String> nombrePorSimbolo = new HashMap<>();
                double costoTotalUSD = 0;

                for (Transaccion tx : txs) {
                    cantidadPorSimbolo.merge(tx.getApiSymbol(), tx.getCantidad(), Double::sum);
                    nombrePorSimbolo.putIfAbsent(tx.getApiSymbol(), tx.getNombreActivo());
                    costoTotalUSD += tx.getCantidad() * tx.getPrecioCompraUSD();
                }

                double valorActualUSD = 0;
                for (Map.Entry<String, Double> entry : cantidadPorSimbolo.entrySet()) {
                    String symbol = entry.getKey();
                    double cantidad = entry.getValue();
                    if (cantidad <= 0) continue;

                    BinanceService.Ticker24h ticker = tickers.get(symbol);
                    if (ticker != null) {
                        double valorActivoUSD = cantidad * ticker.getLastPrice();
                        valorActualUSD += valorActivoUSD;
                        datos.distribucionPortafolio.put(
                            nombrePorSimbolo.getOrDefault(symbol, symbol),
                            valorActivoUSD * datos.tasaUsdMxn
                        );
                    }
                }

                datos.valorTotalMXN = valorActualUSD * datos.tasaUsdMxn;
                double costoTotalMXN = costoTotalUSD * datos.tasaUsdMxn;
                datos.gananciaTotalMXN = datos.valorTotalMXN - costoTotalMXN;
                datos.pctPL = costoTotalMXN > 0 ? (datos.gananciaTotalMXN / costoTotalMXN) * 100.0 : 0.0;

                return datos;
            }
        };

        task.setOnSucceeded(e -> {
            if (task.isCancelled()) return;
            DatosHome d = task.getValue();
            panelMetricas.actualizarDatos(
                d.valorTotalMXN, d.gananciaTotalMXN, d.pctPL,
                d.tasaUsdMxn, d.mejorActivo24h, d.mejorCambio24h
            );
            panelWatchlist.actualizarActivos(d.watchlist);
            panelMovers.actualizarMovers(d.movers);
            panelPortafolio.actualizarDistribucion(d.distribucionPortafolio);
        });

        this.cargaActual = task;
        appContext.getExecutor().submit(task);
    }

    public void dispose() {
        if (cargaActual != null && cargaActual.isRunning()) {
            cargaActual.cancel();
        }
    }

    public Node getView() {
        return view;
    }
}