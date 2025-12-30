package tradingia.UI.componentes;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class PanelWatchlist {
    private final VBox view;

    public PanelWatchlist() {
        view = new VBox(10);
        view.setPadding(new Insets(10));
        view.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 8;");

        Label titulo = new Label("Lista de Seguimiento (Watchlist)");
        titulo.setFont(new Font("Arial Bold", 18));

        TableView<Activo> tabla = new TableView<>();
        
        TableColumn<Activo, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        
        TableColumn<Activo, Double> colPrecio = new TableColumn<>("Precio");
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));

        TableColumn<Activo, Double> colCambio = new TableColumn<>("Cambio (24h)");
        colCambio.setCellValueFactory(new PropertyValueFactory<>("cambio24h"));

        tabla.getColumns().addAll(colNombre, colPrecio, colCambio);
        tabla.setItems(getDatosDeEjemplo());
        
        view.getChildren().addAll(titulo, tabla);
    }

    private ObservableList<Activo> getDatosDeEjemplo() {
        return FXCollections.observableArrayList(
            new Activo("Bitcoin (BTC)", 68000.50, 2.5),
            new Activo("Ethereum (ETH)", 3500.75, 8.5),
            new Activo("Solana (SOL)", 150.25, -1.2)
        );
    }

    public VBox getView() {
        return view;
    }

    public static class Activo {
        private final SimpleStringProperty nombre;
        private final SimpleDoubleProperty precio;
        private final SimpleDoubleProperty cambio24h;

        public Activo(String n, double p, double c) {
            this.nombre = new SimpleStringProperty(n);
            this.precio = new SimpleDoubleProperty(p);
            this.cambio24h = new SimpleDoubleProperty(c);
        }

        public String getNombre() { return nombre.get(); }
        public double getPrecio() { return precio.get(); }
        public double getCambio24h() { return cambio24h.get(); }
    }
}