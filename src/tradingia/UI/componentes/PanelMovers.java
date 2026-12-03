package tradingia.UI.componentes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import tradingia.UI.Estilos;

import java.util.List;
import java.util.function.BiConsumer;

public class PanelMovers {
    private final VBox view;
    private final Label titulo;
    private final BiConsumer<String, String> onSelectMover;

    public static class Mover {
        public final String nombre;
        public final String apiSymbol;
        public final double precio;
        public final double cambio24h;

        public Mover(String nombre, String apiSymbol, double precio, double cambio24h) {
            this.nombre = nombre;
            this.apiSymbol = apiSymbol;
            this.precio = precio;
            this.cambio24h = cambio24h;
        }
    }

    public PanelMovers(BiConsumer<String, String> onSelectMover) {
        this.onSelectMover = onSelectMover;
        view = new VBox(10);
        view.setPadding(new Insets(18));
        view.setStyle(Estilos.STYLE_SURFACE);

        titulo = new Label("🔥  Movers del Mercado (24h)");
        titulo.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
            "-fx-font-size: 15px; " +
            "-fx-font-weight: bold;"
        );

        Label cargando = new Label("⏳  Cargando movers...");
        cargando.setStyle(Estilos.STYLE_TEXT_SECONDARY + " -fx-font-size: 12px;");

        view.getChildren().addAll(titulo, cargando);
    }

    public void actualizarMovers(List<Mover> movers) {
        view.getChildren().setAll(titulo);
        if (movers == null || movers.isEmpty()) {
            Label vacio = new Label("Sin datos disponibles.");
            vacio.setStyle(Estilos.STYLE_TEXT_SECONDARY + " -fx-font-size: 12px;");
            view.getChildren().add(vacio);
            return;
        }

        for (Mover m : movers) {
            String precioStr = m.precio >= 1.0
                ? String.format("$%,.2f", m.precio)
                : String.format("$%.4f", m.precio);
            String cambioStr = String.format("%+.2f%%", m.cambio24h);
            view.getChildren().add(crearFila(m.nombre, m.apiSymbol, precioStr, cambioStr, m.cambio24h >= 0));
        }
    }

    private HBox crearFila(String nombre, String apiSymbol, String precio, String cambio, boolean positivo) {
        Label lblNombre = new Label(nombre);
        lblNombre.setStyle("-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; -fx-font-size: 13px;");

        Label lblPrecio = new Label(precio);
        lblPrecio.setStyle("-fx-text-fill: " + Estilos.TEXT_SECONDARY + "; -fx-font-size: 12px;");

        Label lblCambio = new Label(cambio);
        lblCambio.setStyle(Estilos.styleBadge(positivo));

        Pane spacer = new Pane();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox fila = new HBox(8, lblNombre, spacer, lblPrecio, lblCambio);
        fila.setAlignment(Pos.CENTER_LEFT);
        fila.setPadding(new Insets(8, 8, 8, 8));
        fila.setStyle("-fx-background-color: transparent; -fx-background-radius: 6;");
        fila.setCursor(Cursor.HAND);

        fila.setOnMouseEntered(e -> fila.setStyle(
            "-fx-background-color: " + Estilos.BG_HOVER + "; -fx-background-radius: 6;"
        ));
        fila.setOnMouseExited(e -> fila.setStyle(
            "-fx-background-color: transparent; -fx-background-radius: 6;"
        ));
        fila.setOnMouseClicked(e -> {
            if (onSelectMover != null && apiSymbol != null) {
                onSelectMover.accept(nombre, apiSymbol);
            }
        });

        return fila;
    }

    public VBox getView() { return view; }
}