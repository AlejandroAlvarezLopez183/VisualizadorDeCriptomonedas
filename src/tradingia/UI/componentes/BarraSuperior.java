package tradingia.UI.componentes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import tradingia.UI.Estilos;

public class BarraSuperior {
    private final HBox view;

    public BarraSuperior() {
        // ── Logo ─────────────────────────────────────────────────────────────
        Label lblIcono = new Label("◈");
        lblIcono.setStyle(
            "-fx-text-fill: " + Estilos.ACCENT + "; " +
            "-fx-font-size: 22px;"
        );

        Label lblNombre = new Label("TradingIA");
        lblNombre.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
            "-fx-font-size: 20px; " +
            "-fx-font-weight: bold; " +
            "-fx-font-family: 'Segoe UI', Arial, sans-serif;"
        );

        Label lblBeta = new Label("BETA");
        lblBeta.setStyle(
            "-fx-background-color: " + Estilos.ACCENT_DIM + "; " +
            "-fx-text-fill: #0d1117; " +
            "-fx-font-size: 9px; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 3; " +
            "-fx-padding: 1 5 1 5;"
        );

        HBox logoBox = new HBox(8, lblIcono, lblNombre, lblBeta);
        logoBox.setAlignment(Pos.CENTER_LEFT);

        // ── Spacer ───────────────────────────────────────────────────────────
        Pane spacer = new Pane();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // ── Info derecha ─────────────────────────────────────────────────────
        Label lblMercado = new Label("●  Mercado 24/7 Activo");
        lblMercado.setStyle(
            "-fx-background-color: rgba(34,197,94,0.12); " +
            "-fx-text-fill: " + Estilos.GREEN + "; " +
            "-fx-font-size: 11px; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 12; " +
            "-fx-padding: 4 10 4 10;"
        );

        // ── Layout ───────────────────────────────────────────────────────────
        view = new HBox(12, logoBox, spacer, lblMercado);
        view.setPadding(new Insets(12, 20, 12, 20));
        view.setAlignment(Pos.CENTER_LEFT);
        view.setStyle(Estilos.STYLE_TOPBAR);
    }

    public HBox getView() {
        return view;
    }
}