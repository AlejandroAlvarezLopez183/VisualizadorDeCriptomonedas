package tradingia.UI.componentes;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class PanelMovers {
    private final VBox view;

    public PanelMovers() {
        view = new VBox(10);
        view.setPadding(new Insets(10));
        view.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 8;");
        
        Label titulo = new Label("Movers del Mercado");
        titulo.setFont(new Font("Arial Bold", 18));
        
        view.getChildren().add(titulo);
        view.getChildren().add(crearFilaMover("Cardano (ADA)", "$0.45", "+12.3%", true));
        view.getChildren().add(crearFilaMover("Dogecoin (DOGE)", "$0.15", "+9.8%", true));
        view.getChildren().add(crearFilaMover("Ripple (XRP)", "$0.50", "-3.1%", false));
    }

    private HBox crearFilaMover(String n, String p, String c, boolean esGanador) {
        Label lblNombre = new Label(n);
        Label lblPrecio = new Label(p);
        Label lblCambio = new Label(c);
        
        String color = esGanador ? "#27ae60" : "#c0392b";
        lblCambio.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
        
        Pane spacer = new Pane();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox fila = new HBox(10, lblNombre, spacer, lblPrecio, lblCambio);
        fila.setPadding(new Insets(5));
        return fila;
    }

    public VBox getView() {
        return view;
    }
}