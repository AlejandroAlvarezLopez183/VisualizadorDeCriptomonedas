package tradingia.UI.componentes;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import tradingia.api.BinanceService;
import tradingia.api.CurrencyService;
import tradingia.api.DatabaseService;
import tradingia.modelo.Transaccion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VistaPortafolio {
    private final ScrollPane view;
    private final DatabaseService dbService = new DatabaseService();
    private final BinanceService binanceService = new BinanceService();
    private final CurrencyService currencyService = new CurrencyService();
    private final VBox content;

    public VistaPortafolio() {
        content = new VBox(20);
        content.setPadding(new Insets(20));

        Button addButton = new Button("+ Añadir Activo");
        BorderPane topContainer = new BorderPane();
        topContainer.setRight(addButton);

        addButton.setOnAction(event -> {
            AddTransactionDialog dialog = new AddTransactionDialog();
            dialog.showAndWait().ifPresent(transaccion -> {
                if (transaccion != null) {
                    dbService.guardarTransaccion(transaccion);
                    actualizarVista();
                }
            });
        });

        content.getChildren().add(topContainer);

        view = new ScrollPane(content);
        view.setFitToWidth(true);
        view.setStyle("-fx-background-color: transparent;");

        actualizarVista();
    }

    private void actualizarVista() {
        if (content.getChildren().size() > 1) {
            content.getChildren().remove(1, content.getChildren().size());
        }

        // 1. Preparamos los datos una sola vez
        List<TablaActivosPortafolio.ActivoAgregado> activosCalculados = prepararDatosDelPortafolio();

        // 2. Pasamos los datos calculados a cada componente
        PanelResumenPortafolio resumen = new PanelResumenPortafolio(activosCalculados);
        TablaActivosPortafolio tabla = new TablaActivosPortafolio(activosCalculados);
        GraficoDistribucionPortafolio grafico = new GraficoDistribucionPortafolio(activosCalculados);

        content.getChildren().addAll(resumen.getView(), tabla.getView(), grafico.getView());
    }

    // Este método centraliza toda la lógica de cálculo
    private List<TablaActivosPortafolio.ActivoAgregado> prepararDatosDelPortafolio() {
        List<Transaccion> transacciones = dbService.cargarTransacciones();
        Map<String, TablaActivosPortafolio.ActivoAgregado> activosAgregados = new HashMap<>();
        double tasaUsdMxn = currencyService.getUsdToMxnRate();

        for (Transaccion tx : transacciones) {
            TablaActivosPortafolio.ActivoAgregado activo = activosAgregados.getOrDefault(tx.getApiSymbol(), new TablaActivosPortafolio.ActivoAgregado(tx.getNombreActivo()));
            activo.agregarTransaccion(tx.getCantidad(), tx.getPrecioCompraUSD(), tx.getFechaCompra());
            activosAgregados.put(tx.getApiSymbol(), activo);
        }

        for (Map.Entry<String, TablaActivosPortafolio.ActivoAgregado> entry : activosAgregados.entrySet()) {
            String symbol = entry.getKey();
            TablaActivosPortafolio.ActivoAgregado activo = entry.getValue();

            // Obtenemos el precio actual solo si hay transacciones para ese activo
            if (activo.getCantidad() > 0) {
                try {
                    double precioActualUSD = binanceService.getKlines(symbol, "1m", 1).get(0).getClose();
                    activo.calcularPL(precioActualUSD, tasaUsdMxn);
                } catch (IndexOutOfBoundsException e) {
                    System.err.println("No se pudo obtener el precio para " + symbol);
                    // Si no se puede obtener el precio, se calculan los datos sin P/L
                    activo.calcularSinPL(tasaUsdMxn);
                }
            }
        }
        return new ArrayList<>(activosAgregados.values());
    }

    public Node getView() {
        return view;
    }
}