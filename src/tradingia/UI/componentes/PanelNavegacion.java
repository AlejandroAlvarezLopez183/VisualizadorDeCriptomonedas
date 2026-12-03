package tradingia.UI.componentes;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import tradingia.UI.Estilos;
import tradingia.UI.MenuPrincipal;

public class PanelNavegacion {
    private final VBox view;
    private Button botonActivo;

    public PanelNavegacion(MenuPrincipal menuPrincipal) {
        view = new VBox(6);
        view.setPadding(new Insets(20, 12, 16, 12));
        view.setPrefWidth(215);
        view.setStyle(Estilos.STYLE_NAVBAR);

        // ── Etiqueta de sección ───────────────────────────────────────────────
        Label lblMenu = new Label("NAVEGACIÓN");
        lblMenu.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_MUTED + "; " +
            "-fx-font-size: 10px; " +
            "-fx-font-weight: bold; " +
            "-fx-padding: 0 0 8 10;"
        );
        view.getChildren().add(lblMenu);

        // ── Botones de navegación ─────────────────────────────────────────────
        String[][] items = {
            {"🏠", "Home"},
            {"💼", "Portafolio"},
            {"🪙", "Mercado"},
            {"📰", "Noticias"}
        };

        for (String[] item : items) {
            Button btn = crearBotonNav(item[0] + "   " + item[1]);

            switch (item[1]) {
                case "Home":
                    btn.setOnAction(e -> { activar(btn); menuPrincipal.mostrarVistaHome(); });
                    break;
                case "Portafolio":
                    btn.setOnAction(e -> { activar(btn); menuPrincipal.mostrarVistaPortafolio(); });
                    break;
                case "Mercado":
                    btn.setOnAction(e -> { activar(btn); menuPrincipal.mostrarVistaListaMonedas(); });
                    break;
                case "Noticias":
                    btn.setOnAction(e -> { activar(btn); menuPrincipal.mostrarVistaListaNoticias(); });
                    break;
            }
            view.getChildren().add(btn);

            if ("Home".equals(item[1])) {
                activar(btn);
            }
        }

        // ── Espaciador + Pie de estado ────────────────────────────────────────
        Pane spacer = new Pane();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label lblFuente = new Label("●  SQLite Local • Binance");
        lblFuente.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_MUTED + "; " +
            "-fx-font-size: 11px; " +
            "-fx-padding: 10 10 4 10;"
        );

        view.getChildren().addAll(spacer, lblFuente);
    }

    private Button crearBotonNav(String texto) {
        Button btn = new Button(texto);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle(Estilos.STYLE_NAV_BTN);
        btn.setOnMouseEntered(e -> {
            if (btn != botonActivo) btn.setStyle(Estilos.STYLE_NAV_BTN_HOVER);
        });
        btn.setOnMouseExited(e -> {
            if (btn != botonActivo) btn.setStyle(Estilos.STYLE_NAV_BTN);
        });
        return btn;
    }

    private void activar(Button btn) {
        if (botonActivo != null) botonActivo.setStyle(Estilos.STYLE_NAV_BTN);
        botonActivo = btn;
        botonActivo.setStyle(
            "-fx-background-color: rgba(0,212,170,0.12); " +
            "-fx-text-fill: " + Estilos.ACCENT + "; " +
            "-fx-font-size: 14px; " +
            "-fx-font-weight: bold; " +
            "-fx-alignment: CENTER_LEFT; " +
            "-fx-padding: 11 14 11 14; " +
            "-fx-background-radius: 8; " +
            "-fx-border-color: transparent transparent transparent " + Estilos.ACCENT + "; " +
            "-fx-border-width: 0 0 0 3; " +
            "-fx-cursor: hand;"
        );
    }

    public VBox getView() {
        return view;
    }
}