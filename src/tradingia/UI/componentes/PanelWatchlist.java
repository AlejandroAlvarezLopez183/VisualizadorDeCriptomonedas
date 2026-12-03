package tradingia.UI.componentes;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import tradingia.UI.Estilos;

import java.util.List;
import java.util.function.BiConsumer;

public class PanelWatchlist {
    private final VBox view;
    private final TableView<Activo> tabla;
    private final Label placeholder;

    public PanelWatchlist(BiConsumer<String, String> onSelectActivo) {
        view = new VBox(12);
        view.setPadding(new Insets(18));
        view.setStyle(Estilos.STYLE_SURFACE);

        // ── Título ────────────────────────────────────────────────────────────
        Label titulo = new Label("★  Lista de Seguimiento (Favoritos)");
        titulo.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
            "-fx-font-size: 15px; " +
            "-fx-font-weight: bold;"
        );

        // ── Tabla ─────────────────────────────────────────────────────────────
        tabla = new TableView<>();
        placeholder = new Label("⏳  Cargando favoritos en vivo desde Binance...");
        placeholder.setStyle(Estilos.STYLE_TEXT_SECONDARY + " -fx-font-size: 12px;");
        tabla.setPlaceholder(placeholder);

        tabla.setRowFactory(tv -> {
            TableRow<Activo> row = new TableRow<>();
            row.setCursor(Cursor.HAND);
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && onSelectActivo != null) {
                    Activo item = row.getItem();
                    onSelectActivo.accept(item.getNombre(), item.getApiSymbol());
                }
            });
            return row;
        });
        tabla.setStyle(
            "-fx-background-color: transparent; " +
            "-fx-border-color: transparent; " +
            "-fx-table-cell-border-color: " + Estilos.BORDER + ";"
        );
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabla.setFixedCellSize(38);

        TableColumn<Activo, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        estilizarColumnaTexto(colNombre, false);

        TableColumn<Activo, Double> colPrecio = new TableColumn<>("Precio (USD)");
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colPrecio.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); } 
                else {
                    setText(String.format("$%,.2f", item));
                    setStyle("-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; -fx-alignment: CENTER_RIGHT;");
                }
            }
        });

        TableColumn<Activo, Double> colCambio = new TableColumn<>("Cambio 24h");
        colCambio.setCellValueFactory(new PropertyValueFactory<>("cambio24h"));
        colCambio.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); }
                else {
                    setText(String.format("%+.2f%%", item));
                    setStyle(Estilos.colorPorValor(item) + " -fx-alignment: CENTER_RIGHT;");
                }
            }
        });

        tabla.getColumns().addAll(colNombre, colPrecio, colCambio);
        tabla.setItems(FXCollections.observableArrayList());
        tabla.setPrefHeight(220);

        view.getChildren().addAll(titulo, tabla);
    }

    public void actualizarActivos(List<Activo> activos) {
        if (activos == null || activos.isEmpty()) {
            placeholder.setText("No se pudieron cargar precios desde Binance.");
            tabla.getItems().clear();
        } else {
            tabla.setItems(FXCollections.observableArrayList(activos));
        }
    }

    private <T> void estilizarColumnaTexto(TableColumn<Activo, T> col, boolean center) {
        col.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); }
                else {
                    setText(item.toString());
                    setStyle("-fx-text-fill: " + Estilos.TEXT_PRIMARY + ";" +
                             (center ? " -fx-alignment: CENTER;" : ""));
                }
            }
        });
    }

    public VBox getView() { return view; }

    public static class Activo {
        private final SimpleStringProperty nombre;
        private final String apiSymbol;
        private final SimpleDoubleProperty precio;
        private final SimpleDoubleProperty cambio24h;

        public Activo(String nombre, String apiSymbol, double precio, double cambio24h) {
            this.nombre = new SimpleStringProperty(nombre);
            this.apiSymbol = apiSymbol;
            this.precio = new SimpleDoubleProperty(precio);
            this.cambio24h = new SimpleDoubleProperty(cambio24h);
        }

        public String getNombre()    { return nombre.get(); }
        public String getApiSymbol() { return apiSymbol; }
        public double getPrecio()    { return precio.get(); }
        public double getCambio24h() { return cambio24h.get(); }
    }
}