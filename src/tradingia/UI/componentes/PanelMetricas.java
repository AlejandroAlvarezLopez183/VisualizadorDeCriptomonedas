package tradingia.UI.componentes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class PanelMetricas {
    private final HBox view;

    public PanelMetricas() {
        view = new HBox(20);
        view.setPadding(new Insets(10));
        view.setAlignment(Pos.CENTER);

        VBox tarjetaBalance = crearTarjetaMetrica("Balance Total", "$12,345.67", "+2.1% Verde");
        VBox tarjetaPL = crearTarjetaMetrica("P/L del Día", "-$54.21", "-0.4% Rojo");
        VBox tarjetaCompra = crearTarjetaMetrica("Poder de Compra", "$2,100.00", "");
        VBox tarjetaMejorActivo = crearTarjetaMetrica("Mejor Activo (24h)", "Ethereum", "+8.5% Verde");

        view.getChildren().addAll(tarjetaBalance, tarjetaPL, tarjetaCompra, tarjetaMejorActivo);
    }

    private VBox crearTarjetaMetrica(String titulo, String valor, String cambio) {
        VBox tarjeta = new VBox(5);
        tarjeta.setPrefWidth(200);
        tarjeta.setPadding(new Insets(15));
        tarjeta.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 8;");
        
        Label lblTitulo = new Label(titulo);
        lblTitulo.setStyle("-fx-font-weight: bold;");
        
        Label lblValor = new Label(valor);
        lblValor.setFont(new Font(20));

        tarjeta.getChildren().addAll(lblTitulo, lblValor);

        if (!cambio.isEmpty()) {
            Label lblCambio = new Label(cambio);
            if (cambio.contains("Verde")) lblCambio.setStyle("-fx-text-fill: #27ae60;");
            else if (cambio.contains("Rojo")) lblCambio.setStyle("-fx-text-fill: #c0392b;");
            tarjeta.getChildren().add(lblCambio);
        }
        return tarjeta;
    }

    public HBox getView() {
        return view;
    }
}