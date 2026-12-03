package tradingia.UI.componentes;

import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import tradingia.UI.Estilos;
import tradingia.api.AppContext;
import tradingia.api.BinanceService;
import tradingia.api.CurrencyService;
import tradingia.api.DatabaseService;
import tradingia.modelo.Candlestick;
import tradingia.modelo.Transaccion;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class VistaPortafolio {
    private final ScrollPane view;
    private final AppContext appContext;
    private final DatabaseService dbService;
    private final BinanceService binanceService;
    private final CurrencyService currencyService;
    private final VBox content;
    private Task<DatosPortafolio> cargaActual;

    private static class DatosPortafolio {
        final List<TablaActivosPortafolio.ActivoAgregado> activos;
        final List<Transaccion> transacciones;

        DatosPortafolio(List<TablaActivosPortafolio.ActivoAgregado> activos, List<Transaccion> transacciones) {
            this.activos = activos;
            this.transacciones = transacciones;
        }
    }

    public VistaPortafolio(AppContext appContext) {
        this.appContext = appContext;
        this.dbService = appContext.getDatabaseService();
        this.binanceService = appContext.getBinanceService();
        this.currencyService = appContext.getCurrencyService();

        content = new VBox(20);
        content.setPadding(new Insets(24));
        content.setStyle("-fx-background-color: " + Estilos.BG_DARK + ";");

        // ── Encabezado ────────────────────────────────────────────────────────
        Label lblTitulo = new Label("💼  Mi Portafolio");
        lblTitulo.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
            "-fx-font-size: 20px; " +
            "-fx-font-weight: bold;"
        );

        Button btnAnadir = new Button("＋  Añadir Activo");
        btnAnadir.setStyle(Estilos.STYLE_BTN_PRIMARY);
        btnAnadir.setOnMouseEntered(e -> btnAnadir.setStyle(
            Estilos.STYLE_BTN_PRIMARY.replace(Estilos.ACCENT, Estilos.ACCENT_DIM)
        ));
        btnAnadir.setOnMouseExited(e -> btnAnadir.setStyle(Estilos.STYLE_BTN_PRIMARY));

        btnAnadir.setOnAction(e -> {
            AddTransactionDialog dialog = new AddTransactionDialog(appContext);
            dialog.showAndWait().ifPresent(tx -> {
                if (tx != null) {
                    guardarYActualizar(tx);
                }
            });
        });

        BorderPane topBar = new BorderPane();
        topBar.setLeft(lblTitulo);
        topBar.setRight(btnAnadir);

        content.getChildren().add(topBar);

        view = new ScrollPane(content);
        view.setFitToWidth(true);
        view.setStyle(Estilos.STYLE_SCROLL);

        actualizarVista();
    }

    private void guardarYActualizar(Transaccion tx) {
        mostrarCargando("Guardando transacción y actualizando precios...");
        Task<Void> guardarTask = new Task<>() {
            @Override
            protected Void call() {
                dbService.guardarTransaccion(tx);
                return null;
            }
        };
        guardarTask.setOnSucceeded(e -> actualizarVista());
        guardarTask.setOnFailed(e -> mostrarError("Error al guardar la transacción."));
        appContext.getExecutor().submit(guardarTask);
    }

    private void actualizarVista() {
        cancelarCargaActual();
        mostrarCargando("Cargando portafolio y precios actuales...");

        Task<DatosPortafolio> task = new Task<>() {
            @Override
            protected DatosPortafolio call() {
                return prepararDatosDelPortafolio();
            }
        };

        task.setOnSucceeded(e -> {
            if (task.isCancelled()) return;
            DatosPortafolio datos = task.getValue();
            limpiarContenido();
            PanelResumenPortafolio resumen = new PanelResumenPortafolio(datos.activos);
            TablaActivosPortafolio tabla   = new TablaActivosPortafolio(datos.activos);
            GraficoDistribucionPortafolio grafico = new GraficoDistribucionPortafolio(datos.activos);
            VBox historial = crearPanelHistorial(datos.transacciones);
            content.getChildren().addAll(resumen.getView(), tabla.getView(), grafico.getView(), historial);
        });

        task.setOnFailed(e -> {
            if (task.isCancelled()) return;
            mostrarError("No se pudieron cargar los datos del portafolio. Verifica tu conexión.");
        });

        this.cargaActual = task;
        appContext.getExecutor().submit(task);
    }

    private VBox crearPanelHistorial(List<Transaccion> transacciones) {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(18));
        panel.setStyle(Estilos.STYLE_SURFACE);

        Label titulo = new Label("🧾  Historial de Transacciones");
        titulo.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
            "-fx-font-size: 15px; " +
            "-fx-font-weight: bold;"
        );
        panel.getChildren().add(titulo);

        if (transacciones.isEmpty()) {
            Label vacio = new Label("Aún no has registrado transacciones.");
            vacio.setStyle(Estilos.STYLE_TEXT_SECONDARY + " -fx-font-size: 13px;");
            panel.getChildren().add(vacio);
            return panel;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        for (Transaccion tx : transacciones) {
            Label lblInfo = new Label(String.format(
                Locale.US,
                "%s (%s)  •  %.6f uds @ $%.2f USD  •  %s",
                tx.getNombreActivo(),
                tx.getApiSymbol(),
                tx.getCantidad(),
                tx.getPrecioCompraUSD(),
                sdf.format(new Date(tx.getFechaCompra()))
            ));
            lblInfo.setStyle(Estilos.STYLE_TEXT_PRIMARY + " -fx-font-size: 13px;");

            Pane spacer = new Pane();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button btnEditar = new Button("Editar");
            btnEditar.setStyle(Estilos.STYLE_BTN_GHOST);
            btnEditar.setOnAction(e -> mostrarDialogoEditar(tx));

            Button btnEliminar = new Button("Eliminar");
            btnEliminar.setStyle(
                "-fx-background-color: rgba(248,81,73,0.12); " +
                "-fx-text-fill: " + Estilos.RED + "; " +
                "-fx-font-size: 12px; " +
                "-fx-background-radius: 5; " +
                "-fx-cursor: hand; " +
                "-fx-padding: 4 10 4 10;"
            );
            btnEliminar.setOnAction(e -> confirmarYEliminar(tx));

            HBox fila = new HBox(10, lblInfo, spacer, btnEditar, btnEliminar);
            fila.setAlignment(Pos.CENTER_LEFT);
            fila.setPadding(new Insets(8, 10, 8, 10));
            fila.setStyle(
                "-fx-background-color: " + Estilos.BG_DARK + "; " +
                "-fx-background-radius: 6; " +
                "-fx-border-color: " + Estilos.BORDER + "; " +
                "-fx-border-radius: 6;"
            );
            panel.getChildren().add(fila);
        }

        return panel;
    }

    private void mostrarDialogoEditar(Transaccion tx) {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Editar Transacción — " + tx.getNombreActivo());
        Estilos.aplicarTema(dialog.getDialogPane());
        dialog.getDialogPane().setStyle(
            "-fx-background-color: " + Estilos.BG_SURFACE + "; " +
            "-fx-border-color: " + Estilos.BORDER + ";"
        );

        TextField qtyField = new TextField(String.format(Locale.US, "%s", tx.getCantidad()));
        qtyField.setStyle(Estilos.STYLE_INPUT);
        TextField priceField = new TextField(String.format(Locale.US, "%.2f", tx.getPrecioCompraUSD()));
        priceField.setStyle(Estilos.STYLE_INPUT);

        Label lblError = new Label();
        lblError.setStyle(Estilos.STYLE_TEXT_RED + " -fx-font-size: 12px;");
        lblError.setVisible(false);
        lblError.setManaged(false);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(16));

        Label l1 = new Label("Cantidad:");
        l1.setStyle(Estilos.STYLE_TEXT_SECONDARY);
        Label l2 = new Label("Precio Compra (USD):");
        l2.setStyle(Estilos.STYLE_TEXT_SECONDARY);

        grid.add(l1, 0, 0);
        grid.add(qtyField, 1, 0);
        grid.add(l2, 0, 1);
        grid.add(priceField, 1, 1);
        grid.add(lblError, 0, 2, 2, 1);

        dialog.getDialogPane().setContent(grid);

        ButtonType btnGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().setAll(btnGuardar, ButtonType.CANCEL);

        Button okBtn = (Button) dialog.getDialogPane().lookupButton(btnGuardar);
        okBtn.setStyle(Estilos.STYLE_BTN_PRIMARY);
        okBtn.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                double cant = Double.parseDouble(qtyField.getText().trim().replace(",", "."));
                double precio = Double.parseDouble(priceField.getText().trim().replace(",", "."));
                if (cant <= 0 || precio <= 0) {
                    throw new NumberFormatException();
                }
                tx.setCantidad(cant);
                tx.setPrecioCompraUSD(precio);
            } catch (NumberFormatException ex) {
                lblError.setText("⚠ Ingresa una cantidad y precio válidos (> 0).");
                lblError.setVisible(true);
                lblError.setManaged(true);
                dialog.getDialogPane().getScene().getWindow().sizeToScene();
                event.consume();
            }
        });

        dialog.setResultConverter(btn -> btn == btnGuardar);
        dialog.showAndWait().ifPresent(ok -> {
            if (Boolean.TRUE.equals(ok)) {
                mostrarCargando("Actualizando transacción...");
                Task<Void> task = new Task<>() {
                    @Override
                    protected Void call() {
                        dbService.actualizarTransaccion(tx);
                        return null;
                    }
                };
                task.setOnSucceeded(e -> actualizarVista());
                task.setOnFailed(e -> mostrarError("Error al actualizar la transacción."));
                appContext.getExecutor().submit(task);
            }
        });
    }

    private void confirmarYEliminar(Transaccion tx) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar Transacción");
        Estilos.aplicarTema(confirm.getDialogPane());
        confirm.setHeaderText("¿Eliminar esta transacción de " + tx.getNombreActivo() + "?");
        confirm.setContentText("Esta acción no se puede deshacer.");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                mostrarCargando("Eliminando transacción...");
                Task<Void> task = new Task<>() {
                    @Override
                    protected Void call() {
                        dbService.eliminarTransaccion(tx.getId());
                        return null;
                    }
                };
                task.setOnSucceeded(e -> actualizarVista());
                task.setOnFailed(e -> mostrarError("Error al eliminar la transacción."));
                appContext.getExecutor().submit(task);
            }
        });
    }

    private void limpiarContenido() {
        if (content.getChildren().size() > 1) {
            content.getChildren().remove(1, content.getChildren().size());
        }
    }

    private void mostrarCargando(String mensaje) {
        limpiarContenido();
        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setPrefSize(28, 28);
        Label lbl = new Label(mensaje);
        lbl.setStyle(Estilos.STYLE_TEXT_SECONDARY + " -fx-font-size: 13px;");
        HBox box = new HBox(12, spinner, lbl);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(16));
        box.setStyle(Estilos.STYLE_SURFACE);
        content.getChildren().add(box);
    }

    private void mostrarError(String mensaje) {
        limpiarContenido();
        Label lbl = new Label("⚠  " + mensaje);
        lbl.setStyle(Estilos.STYLE_TEXT_RED + " -fx-font-size: 13px;");
        content.getChildren().add(lbl);
    }

    private void cancelarCargaActual() {
        if (cargaActual != null && cargaActual.isRunning()) {
            cargaActual.cancel();
        }
    }

    public void dispose() {
        cancelarCargaActual();
    }

    private DatosPortafolio prepararDatosDelPortafolio() {
        List<Transaccion> txs = dbService.cargarTransacciones();
        Map<String, TablaActivosPortafolio.ActivoAgregado> map = new HashMap<>();
        double tasaUsdMxn = currencyService.getUsdToMxnRate();

        for (Transaccion tx : txs) {
            TablaActivosPortafolio.ActivoAgregado a = map.getOrDefault(
                tx.getApiSymbol(),
                new TablaActivosPortafolio.ActivoAgregado(tx.getNombreActivo())
            );
            a.agregarTransaccion(tx.getCantidad(), tx.getPrecioCompraUSD(), tx.getFechaCompra());
            map.put(tx.getApiSymbol(), a);
        }

        for (Map.Entry<String, TablaActivosPortafolio.ActivoAgregado> entry : map.entrySet()) {
            TablaActivosPortafolio.ActivoAgregado a = entry.getValue();
            if (a.getCantidad() > 0) {
                List<Candlestick> klines = binanceService.getKlines(entry.getKey(), "1m", 1);
                if (klines != null && !klines.isEmpty()) {
                    double precio = klines.get(0).getClose();
                    a.calcularPL(precio, tasaUsdMxn);
                } else {
                    System.err.println("Sin precio para: " + entry.getKey());
                    a.calcularSinPL(tasaUsdMxn);
                }
            }
        }
        return new DatosPortafolio(new ArrayList<>(map.values()), txs);
    }

    public Node getView() { return view; }
}