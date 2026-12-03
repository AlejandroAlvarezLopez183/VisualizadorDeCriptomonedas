package tradingia.UI.componentes;

import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import tradingia.UI.Estilos;
import tradingia.api.AppContext;
import tradingia.api.BinanceService;
import tradingia.api.DatabaseService;
import tradingia.modelo.Candlestick;
import tradingia.modelo.Moneda;
import tradingia.modelo.Transaccion;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class AddTransactionDialog extends Dialog<Transaccion> {

    private final AppContext appContext;
    private final DatabaseService databaseService;
    private final BinanceService binanceService;
    private final List<Moneda> allCoins = new ArrayList<>();

    public AddTransactionDialog(AppContext appContext) {
        this.appContext = appContext;
        this.databaseService = appContext.getDatabaseService();
        this.binanceService = appContext.getBinanceService();

        setTitle("Añadir Nueva Transacción");
        getDialogPane().setPrefWidth(520);
        Estilos.aplicarTema(getDialogPane());

        // ── Estilo del diálogo ────────────────────────────────────────────────
        getDialogPane().setStyle(
            "-fx-background-color: " + Estilos.BG_SURFACE + "; " +
            "-fx-border-color: " + Estilos.BORDER + "; " +
            "-fx-border-width: 1;"
        );

        // ── Vista de selección de moneda ──────────────────────────────────────
        Label lblSelecciona = new Label("Selecciona un activo:");
        lblSelecciona.setStyle(Estilos.STYLE_TEXT_SECONDARY);

        TextField searchBox = new TextField();
        searchBox.setPromptText("🔍  Buscar moneda...");
        searchBox.setStyle(Estilos.STYLE_INPUT);
        searchBox.setDisable(true);

        ListView<Moneda> coinListView = new ListView<>();
        coinListView.setStyle(
            "-fx-background-color: " + Estilos.BG_DARK + "; " +
            "-fx-border-color: " + Estilos.BORDER + "; " +
            "-fx-border-radius: 6; " +
            "-fx-background-radius: 6;"
        );
        coinListView.setPrefHeight(200);

        Label lblPlaceholder = new Label("⏳  Cargando monedas...");
        lblPlaceholder.setStyle(Estilos.STYLE_TEXT_SECONDARY + " -fx-font-size: 13px;");
        coinListView.setPlaceholder(lblPlaceholder);

        coinListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Moneda item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText(item.getNombre());
                    setStyle(
                        "-fx-background-color: transparent; " +
                        "-fx-text-fill: " + Estilos.TEXT_PRIMARY + ";"
                    );
                }
            }
        });

        searchBox.textProperty().addListener((obs, old, val) ->
            coinListView.getItems().setAll(allCoins.stream()
                .filter(c -> c.getNombre().toLowerCase().contains(val.toLowerCase()))
                .collect(Collectors.toList()))
        );

        VBox selectionView = new VBox(10, lblSelecciona, searchBox, coinListView);
        selectionView.setPadding(new Insets(10));
        getDialogPane().setContent(selectionView);

        coinListView.getSelectionModel().selectedItemProperty().addListener(
            (obs, old, sel) -> { if (sel != null) mostrarFormulario(sel); }
        );

        getDialogPane().getButtonTypes().add(ButtonType.CANCEL);
        getDialogPane().lookupButton(ButtonType.CANCEL).setStyle(
            "-fx-background-color: transparent; " +
            "-fx-text-fill: " + Estilos.TEXT_SECONDARY + "; " +
            "-fx-border-color: " + Estilos.BORDER + "; " +
            "-fx-border-radius: 4; " +
            "-fx-padding: 6 14 6 14;"
        );

        cargarMonedasAsync(coinListView, searchBox, lblPlaceholder);
    }

    private void cargarMonedasAsync(ListView<Moneda> coinListView, TextField searchBox, Label lblPlaceholder) {
        Task<List<Moneda>> task = new Task<>() {
            @Override
            protected List<Moneda> call() {
                return databaseService.cargarMonedas();
            }
        };

        task.setOnSucceeded(e -> {
            List<Moneda> monedas = task.getValue();
            allCoins.clear();
            if (monedas != null && !monedas.isEmpty()) {
                allCoins.addAll(monedas);
                coinListView.getItems().setAll(allCoins);
                searchBox.setDisable(false);
            } else {
                lblPlaceholder.setText("No se encontraron monedas en la base de datos local.");
            }
        });

        task.setOnFailed(e -> lblPlaceholder.setText("⚠ Error al cargar monedas desde la base de datos local."));
        appContext.getExecutor().submit(task);
    }

    private void mostrarFormulario(Moneda moneda) {
        // ── Labels de las filas ───────────────────────────────────────────────
        String labelStyle = Estilos.STYLE_TEXT_SECONDARY + " -fx-font-size: 13px;";

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(16));
        grid.setStyle("-fx-background-color: " + Estilos.BG_SURFACE + ";");

        LocalTime ahora = LocalTime.now();

        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setStyle(Estilos.STYLE_INPUT);

        TextField hourField = new TextField(String.format("%02d", ahora.getHour()));
        hourField.setPromptText("HH (0-23)");
        hourField.setStyle(Estilos.STYLE_INPUT);
        hourField.setPrefWidth(80);

        TextField minuteField = new TextField(String.format("%02d", ahora.getMinute()));
        minuteField.setPromptText("mm (0-59)");
        minuteField.setStyle(Estilos.STYLE_INPUT);
        minuteField.setPrefWidth(80);

        Label lblSeparador = new Label(":");
        lblSeparador.setStyle(Estilos.STYLE_TEXT_PRIMARY + " -fx-font-weight: bold;");

        HBox timeBox = new HBox(6, hourField, lblSeparador, minuteField);
        timeBox.setAlignment(Pos.CENTER_LEFT);

        TextField qtyField = new TextField();
        qtyField.setPromptText("Ej: 0.5");
        qtyField.setStyle(Estilos.STYLE_INPUT);

        Label lblPrecioActual = new Label("⏳  Consultando precio actual en Binance...");
        lblPrecioActual.setStyle(Estilos.STYLE_TEXT_SECONDARY + " -fx-font-size: 12px;");
        lblPrecioActual.setWrapText(true);

        TextField priceField = new TextField();
        priceField.setPromptText("Cargando precio...");
        priceField.setStyle(Estilos.STYLE_INPUT);

        Task<List<Candlestick>> precioTask = new Task<>() {
            @Override
            protected List<Candlestick> call() {
                return binanceService.getKlines(moneda.getApiSymbol(), "1m", 1);
            }
        };
        precioTask.setOnSucceeded(e -> {
            List<Candlestick> klines = precioTask.getValue();
            if (klines != null && !klines.isEmpty()) {
                double precioActual = klines.get(0).getClose();
                lblPrecioActual.setText(String.format(Locale.US, "Precio actual: $%.2f USD", precioActual));
                lblPrecioActual.setStyle(Estilos.STYLE_TEXT_ACCENT + " -fx-font-size: 12px;");
                if (priceField.getText().trim().isEmpty()) {
                    priceField.setText(String.format(Locale.US, "%.2f", precioActual));
                }
            } else {
                lblPrecioActual.setText("⚠ Precio actual no disponible en Binance. Ingrésalo manualmente.");
                lblPrecioActual.setStyle(Estilos.STYLE_TEXT_RED + " -fx-font-size: 12px;");
                priceField.setPromptText("Ej: 65000.00");
            }
        });
        precioTask.setOnFailed(e -> {
            lblPrecioActual.setText("⚠ Error al consultar Binance. Ingrésalo manualmente.");
            lblPrecioActual.setStyle(Estilos.STYLE_TEXT_RED + " -fx-font-size: 12px;");
            priceField.setPromptText("Ej: 65000.00");
        });
        appContext.getExecutor().submit(precioTask);

        Label lblNombreMoneda = new Label(moneda.getNombre());
        lblNombreMoneda.setStyle(Estilos.STYLE_TEXT_PRIMARY + " -fx-font-size: 14px; -fx-font-weight: bold;");

        Label lblError = new Label();
        lblError.setStyle(Estilos.STYLE_TEXT_RED + " -fx-font-size: 12px;");
        lblError.setWrapText(true);
        lblError.setVisible(false);
        lblError.setManaged(false);

        addRow(grid, 0, "Activo:",            lblNombreMoneda, labelStyle);
        addRow(grid, 1, "Cantidad:",          qtyField, labelStyle);
        addRow(grid, 2, "Fecha de compra:",   datePicker, labelStyle);
        addRow(grid, 3, "Hora de compra:",    timeBox, labelStyle);
        addRow(grid, 4, "Precio (USD):",      priceField, labelStyle);
        grid.add(lblPrecioActual, 0, 5, 2, 1);
        grid.add(lblError, 0, 6, 2, 1);

        getDialogPane().setContent(grid);

        ButtonType btnAnadir = new ButtonType("Añadir", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().setAll(btnAnadir, ButtonType.CANCEL);

        Button okButton = (Button) getDialogPane().lookupButton(btnAnadir);
        okButton.setStyle(Estilos.STYLE_BTN_PRIMARY);
        getDialogPane().lookupButton(ButtonType.CANCEL).setStyle(
            "-fx-background-color: transparent; " +
            "-fx-text-fill: " + Estilos.TEXT_SECONDARY + "; " +
            "-fx-border-color: " + Estilos.BORDER + "; " +
            "-fx-border-radius: 4; " +
            "-fx-padding: 6 14 6 14;"
        );

        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            String error = validarFormulario(qtyField, priceField, datePicker, hourField, minuteField);
            if (error != null) {
                lblError.setText("⚠ " + error);
                lblError.setVisible(true);
                lblError.setManaged(true);
                getDialogPane().getScene().getWindow().sizeToScene();
                event.consume();
            } else {
                lblError.setVisible(false);
                lblError.setManaged(false);
            }
        });

        setResultConverter(btn -> {
            if (btn == btnAnadir) {
                try {
                    LocalDate date = datePicker.getValue();
                    int hour   = Integer.parseInt(hourField.getText().trim());
                    int minute = Integer.parseInt(minuteField.getText().trim());
                    long ts = date.atTime(hour, minute)
                                  .atZone(ZoneId.systemDefault())
                                  .toInstant().toEpochMilli();

                    Transaccion tx = new Transaccion();
                    tx.setNombreActivo(moneda.getNombre());
                    tx.setApiSymbol(moneda.getApiSymbol());
                    tx.setCantidad(parseNumero(qtyField.getText()));
                    tx.setPrecioCompraUSD(parseNumero(priceField.getText()));
                    tx.setFechaCompra(ts);
                    return tx;
                } catch (Exception e) {
                    System.err.println("Error en formulario: " + e.getMessage());
                    return null;
                }
            }
            return null;
        });
    }

    private String validarFormulario(TextField qtyField, TextField priceField,
                                     DatePicker datePicker, TextField hourField, TextField minuteField) {
        try {
            double cantidad = parseNumero(qtyField.getText());
            if (cantidad <= 0) {
                return "La cantidad debe ser mayor a 0.";
            }
        } catch (NumberFormatException e) {
            return "Ingresa una cantidad numérica válida (ej: 0.5).";
        }

        if (datePicker.getValue() == null) {
            return "Selecciona una fecha de compra válida.";
        }

        try {
            int hour = Integer.parseInt(hourField.getText().trim());
            int minute = Integer.parseInt(minuteField.getText().trim());
            if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
                return "La hora debe estar entre 0-23 y los minutos entre 0-59.";
            }
        } catch (NumberFormatException e) {
            return "Ingresa una hora y minutos válidos (HH y mm).";
        }

        try {
            double precio = parseNumero(priceField.getText());
            if (precio <= 0) {
                return "El precio debe ser mayor a 0.";
            }
        } catch (NumberFormatException e) {
            return "Ingresa un precio numérico válido en USD.";
        }

        return null;
    }

    private double parseNumero(String texto) {
        return Double.parseDouble(texto.trim().replace(",", "."));
    }

    private void addRow(GridPane grid, int row, String labelText, javafx.scene.Node field, String labelStyle) {
        Label lbl = new Label(labelText);
        lbl.setStyle(labelStyle);
        grid.add(lbl, 0, row);
        grid.add(field, 1, row);
    }
}