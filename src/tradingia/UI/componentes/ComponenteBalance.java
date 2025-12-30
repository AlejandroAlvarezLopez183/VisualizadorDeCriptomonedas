package tradingia.UI.componentes;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ComponenteBalance {
    private final VBox view;

    // EL CONSTRUCTOR AHORA RECIBE LA VISTA QUE LO CONTROLA
    public ComponenteBalance(VistaDetalleMoneda vistaController) {
        HBox botones = new HBox(10);
        botones.setAlignment(Pos.CENTER);

        String[] periodos = {"1H", "1D", "1S", "1M", "3M", "1A"};
        for(String periodo : periodos) {
            Button boton = new Button(periodo);

            // AÑADIMOS LA ACCIÓN AL BOTÓN
            boton.setOnAction(event -> {
                // Le decimos al controlador que actualice la gráfica con este periodo
                vistaController.actualizarGrafica(periodo);
            });

            botones.getChildren().add(boton);
        }

        view = new VBox(10, botones);
        view.setStyle("-fx-background-color: #ecf0f1; -fx-padding: 10; -fx-background-radius: 5;");
    }

    public VBox getView() {
        return view;
    }
}