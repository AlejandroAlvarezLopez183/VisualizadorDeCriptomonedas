package tradingia.UI.componentes;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import tradingia.api.BinanceService;
import tradingia.api.SupabaseService;
import tradingia.modelo.Moneda;
import tradingia.modelo.Transaccion;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class AddTransactionDialog extends Dialog<Transaccion> {

    private final SupabaseService supabaseService = new SupabaseService();
    private final BinanceService binanceService = new BinanceService();

    public AddTransactionDialog() {
        setTitle("Añadir Nueva Transacción");

        // --- AQUÍ ESTÁ EL CAMBIO ---
        // Le damos un ancho preferido al panel del diálogo. 500px es un buen tamaño.
        getDialogPane().setPrefWidth(500);

        // --- Parte 1: Selección de Moneda ---
        VBox selectionView = new VBox(10);
        selectionView.setPadding(new Insets(10)); // Añadimos un poco de padding
        TextField searchBox = new TextField();
        searchBox.setPromptText("Buscar moneda...");
        ListView<Moneda> coinListView = new ListView<>();
        List<Moneda> allCoins = supabaseService.getMonedas();
        coinListView.getItems().addAll(allCoins);
        coinListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Moneda item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNombre());
            }
        });

        searchBox.textProperty().addListener((obs, oldVal, newVal) -> {
            coinListView.getItems().setAll(allCoins.stream()
                    .filter(c -> c.getNombre().toLowerCase().contains(newVal.toLowerCase()))
                    .collect(Collectors.toList()));
        });

        selectionView.getChildren().addAll(new Label("Selecciona un activo:"), searchBox, coinListView);
        getDialogPane().setContent(selectionView);

        coinListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selectedCoin) -> {
            if (selectedCoin != null) {
                showTransactionForm(selectedCoin);
            }
        });

        getDialogPane().getButtonTypes().add(ButtonType.CANCEL);
    }

    private void showTransactionForm(Moneda selectedCoin) {
        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(10);
        // Ajustamos el padding para que se vea mejor con el nuevo ancho
        formGrid.setPadding(new Insets(20));

        DatePicker datePicker = new DatePicker(LocalDate.now());
        TextField hourField = new TextField();
        hourField.setPromptText("HH (0-23)");
        TextField minuteField = new TextField();
        minuteField.setPromptText("mm (0-59)");

        HBox timeBox = new HBox(5, hourField, new Label(":"), minuteField);

        TextField quantityField = new TextField();
        quantityField.setPromptText("Ej: 0.5");

        double currentPriceUSD = binanceService.getKlines(selectedCoin.getApiSymbol(), "1m", 1).get(0).getClose();
        Label currentPriceLabel = new Label(String.format("Precio actual: $%.2f USD", currentPriceUSD));
        TextField priceField = new TextField(String.format("%.2f", currentPriceUSD));
        priceField.setPromptText("Precio de compra en USD");

        formGrid.add(new Label("Activo:"), 0, 0);
        formGrid.add(new Label(selectedCoin.getNombre()), 1, 0);
        formGrid.add(new Label("Cantidad:"), 0, 1);
        formGrid.add(quantityField, 1, 1);
        formGrid.add(new Label("Fecha de Compra:"), 0, 2);
        formGrid.add(datePicker, 1, 2);
        formGrid.add(new Label("Hora de Compra:"), 0, 3);
        formGrid.add(timeBox, 1, 3);
        formGrid.add(new Label("Precio (USD):"), 0, 4);
        formGrid.add(priceField, 1, 4);
        formGrid.add(currentPriceLabel, 0, 5, 2, 1);

        getDialogPane().setContent(formGrid);
        ButtonType addButtonType = new ButtonType("Añadir", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().setAll(addButtonType, ButtonType.CANCEL);

        setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                try {
                    LocalDate date = datePicker.getValue();
                    int hour = Integer.parseInt(hourField.getText());
                    int minute = Integer.parseInt(minuteField.getText());

                    LocalDateTime localDateTime = date.atTime(hour, minute);
                    long timestamp = localDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();

                    Transaccion tx = new Transaccion();
                    tx.setNombreActivo(selectedCoin.getNombre());
                    tx.setApiSymbol(selectedCoin.getApiSymbol());
                    tx.setCantidad(Double.parseDouble(quantityField.getText()));
                    tx.setPrecioCompraUSD(Double.parseDouble(priceField.getText()));
                    tx.setFechaCompra(timestamp);
                    return tx;
                } catch (Exception e) {
                    System.err.println("Error en el formato de los datos del formulario: " + e.getMessage());
                    return null;
                }
            }
            return null;
        });
    }
}