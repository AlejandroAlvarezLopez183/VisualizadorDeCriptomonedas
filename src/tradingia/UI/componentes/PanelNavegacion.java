package tradingia.UI.componentes;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import tradingia.UI.MenuPrincipal;

public class PanelNavegacion {
    private final VBox view;

    public PanelNavegacion(MenuPrincipal menuPrincipal) {
        view = new VBox(10);
        view.setPadding(new Insets(15));
        view.setStyle("-fx-background-color: #34495e;");

        String[] nombresBotones = {"Home", "Portafolio", "Monedas", "Noticias", "Comentarios"};
        for (String nombre : nombresBotones) {
            Button boton = new Button(nombre);
            boton.setMaxWidth(Double.MAX_VALUE);
            boton.setStyle("-fx-background-color: #5d6d7e; -fx-text-fill: white; -fx-font-size: 14px;");

            // Asignar acciones a los botones
            switch (nombre) {
                case "Home":
                    boton.setOnAction(e -> menuPrincipal.mostrarVistaHome());
                    break;
                case "Portafolio":
                    boton.setOnAction(e -> menuPrincipal.mostrarVistaPortafolio());
                    break;
                case "Monedas":
                    boton.setOnAction(e -> menuPrincipal.mostrarVistaListaMonedas());
                    break;
                case "Noticias":
                    boton.setOnAction(e -> menuPrincipal.mostrarVistaListaNoticias());
                    break;
                default:
                    boton.setOnAction(e -> System.out.println("Botón presionado: " + nombre));
                    break;
            }
            view.getChildren().add(boton);
        }
    }

    public VBox getView() {
        return view;
    }
}