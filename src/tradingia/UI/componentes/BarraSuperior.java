package tradingia.UI.componentes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;

public class BarraSuperior {
    private final HBox view;

    public BarraSuperior() {
        Label titulo = new Label("TradingIA Dashboard");
        titulo.setFont(new Font("Arial", 24));
        titulo.setStyle("-fx-text-fill: #FFFFFF;");

        view = new HBox(titulo);
        view.setPadding(new Insets(15));
        view.setAlignment(Pos.CENTER_LEFT);
        view.setStyle("-fx-background-color: #2c3e50;");
    }

    public HBox getView() {
        return view;
    }
}