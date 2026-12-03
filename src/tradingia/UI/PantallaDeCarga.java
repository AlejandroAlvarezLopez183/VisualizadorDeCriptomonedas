package tradingia.UI;

import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Pantalla de bienvenida/carga de la aplicación.
 * Tema dark mode con spinner y animación fade-in.
 */
public class PantallaDeCarga {

    private final BorderPane root;

    public PantallaDeCarga() {
        // ── Spinner ──────────────────────────────────────────────────────────
        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setPrefSize(64, 64);
        spinner.setStyle(
            "-fx-accent: " + Estilos.ACCENT + ";"
        );

        // ── Logo / título ────────────────────────────────────────────────────
        Label lblLogo = new Label("TradingIA");
        lblLogo.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
            "-fx-font-size: 36px; " +
            "-fx-font-weight: bold; " +
            "-fx-font-family: 'Segoe UI', Arial, sans-serif;"
        );

        Label lblSubtitulo = new Label("Dashboard de Criptomonedas");
        lblSubtitulo.setStyle(
            "-fx-text-fill: " + Estilos.ACCENT + "; " +
            "-fx-font-size: 14px; " +
            "-fx-font-family: 'Segoe UI', Arial, sans-serif;"
        );

        // ── Estado de carga ──────────────────────────────────────────────────
        Label lblCargando = new Label("Iniciando TradingIA...");
        lblCargando.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_SECONDARY + "; " +
            "-fx-font-size: 13px; " +
            "-fx-font-family: 'Segoe UI', Arial, sans-serif;"
        );

        // ── Layout ───────────────────────────────────────────────────────────
        VBox vbox = new VBox(16, lblLogo, lblSubtitulo, spinner, lblCargando);
        vbox.setAlignment(Pos.CENTER);

        root = new BorderPane(vbox);
        root.setStyle("-fx-background-color: " + Estilos.BG_DARK + ";");

        // ── Animación fade-in ────────────────────────────────────────────────
        FadeTransition fade = new FadeTransition(Duration.millis(800), root);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    /**
     * Devuelve el panel raíz para ser usado como Scene root.
     */
    public BorderPane getRoot() {
        return root;
    }
}