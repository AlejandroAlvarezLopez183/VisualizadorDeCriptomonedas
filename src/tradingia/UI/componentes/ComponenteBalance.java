package tradingia.UI.componentes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import tradingia.UI.Estilos;

public class ComponenteBalance {
    private final HBox view;
    private Button botonActivo;

    public ComponenteBalance(VistaDetalleMoneda vistaController) {
        Label lblPeriodo = new Label("PERIODO");
        lblPeriodo.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_MUTED + "; " +
            "-fx-font-size: 11px; " +
            "-fx-font-weight: bold;"
        );

        HBox botones = new HBox(6);
        botones.setAlignment(Pos.CENTER_LEFT);
        botones.setPadding(new Insets(4));
        botones.setStyle(
            "-fx-background-color: " + Estilos.BG_DARK + "; " +
            "-fx-background-radius: 8; " +
            "-fx-border-color: " + Estilos.BORDER + "; " +
            "-fx-border-radius: 8;"
        );

        String[] periodos = {"1H", "1D", "1S", "1M", "3M", "1A"};
        for (String periodo : periodos) {
            Button boton = new Button(periodo);
            boton.getStyleClass().add("period-btn");
            boton.setOnAction(event -> {
                marcarActivo(boton);
                vistaController.actualizarGrafica(periodo);
            });
            botones.getChildren().add(boton);

            if ("1H".equals(periodo)) {
                marcarActivo(boton);
            }
        }

        Pane spacer = new Pane();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox leyenda = new HBox(12,
            crearPill("● Compra", Estilos.GREEN),
            crearPill("● Venta", Estilos.RED),
            crearPill("● Mantener", Estilos.TEXT_SECONDARY)
        );
        leyenda.setAlignment(Pos.CENTER_RIGHT);

        view = new HBox(14, lblPeriodo, botones, spacer, leyenda);
        view.setAlignment(Pos.CENTER_LEFT);
        view.setPadding(new Insets(12, 16, 12, 16));
        view.setStyle(Estilos.STYLE_SURFACE);
    }

    private void marcarActivo(Button boton) {
        if (botonActivo != null) {
            botonActivo.getStyleClass().remove("period-btn-active");
            if (!botonActivo.getStyleClass().contains("period-btn")) {
                botonActivo.getStyleClass().add("period-btn");
            }
        }
        botonActivo = boton;
        botonActivo.getStyleClass().remove("period-btn");
        if (!botonActivo.getStyleClass().contains("period-btn-active")) {
            botonActivo.getStyleClass().add("period-btn-active");
        }
    }

    private Label crearPill(String texto, String color) {
        Label lbl = new Label(texto);
        lbl.setStyle(
            "-fx-text-fill: " + color + "; " +
            "-fx-font-size: 11px; " +
            "-fx-font-weight: bold;"
        );
        return lbl;
    }

    public HBox getView() {
        return view;
    }
}