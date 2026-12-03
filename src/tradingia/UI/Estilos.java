package tradingia.UI;

import javafx.scene.Scene;
import javafx.scene.control.DialogPane;

import java.net.URL;

/**
 * Paleta centralizada y utilidades de estilo del tema Dark Fintech de TradingIA.
 */
public final class Estilos {

    private static final String THEME_CSS_PATH = "/tradingia/UI/theme.css";

    // ── Paleta ──────────────────────────────────────────────────────────────
    public static final String BG_DARK      = "#0b0f17";
    public static final String BG_SURFACE   = "#111827";
    public static final String BG_CARD      = "#182235";
    public static final String BG_HOVER     = "#1e293b";
    public static final String TOPBAR       = "#070a10";
    public static final String BORDER       = "#1f2937";
    public static final String BORDER_LIGHT = "#2d3b55";

    public static final String ACCENT       = "#00d4aa";
    public static final String ACCENT_DIM   = "#00b392";
    public static final String GREEN        = "#22c55e";
    public static final String RED          = "#ef4444";

    public static final String TEXT_PRIMARY   = "#f1f5f9";
    public static final String TEXT_SECONDARY = "#94a3b8";
    public static final String TEXT_MUTED     = "#64748b";

    // ── Fondos compuestos ────────────────────────────────────────────────────
    public static final String STYLE_ROOT =
            "-fx-background-color: " + BG_DARK + ";";

    public static final String STYLE_SURFACE =
            "-fx-background-color: " + BG_SURFACE + "; " +
            "-fx-background-radius: 12; " +
            "-fx-border-color: " + BORDER + "; " +
            "-fx-border-radius: 12; " +
            "-fx-border-width: 1;";

    public static final String STYLE_CARD =
            "-fx-background-color: " + BG_CARD + "; " +
            "-fx-background-radius: 12; " +
            "-fx-border-color: " + BORDER_LIGHT + "; " +
            "-fx-border-radius: 12; " +
            "-fx-border-width: 1;";

    public static final String STYLE_TOPBAR =
            "-fx-background-color: " + TOPBAR + "; " +
            "-fx-border-color: " + BORDER + "; " +
            "-fx-border-width: 0 0 1 0;";

    public static final String STYLE_NAVBAR =
            "-fx-background-color: " + BG_SURFACE + "; " +
            "-fx-border-color: " + BORDER + "; " +
            "-fx-border-width: 0 1 0 0;";

    // ── Textos ───────────────────────────────────────────────────────────────
    public static final String STYLE_TEXT_PRIMARY =
            "-fx-text-fill: " + TEXT_PRIMARY + ";";

    public static final String STYLE_TEXT_SECONDARY =
            "-fx-text-fill: " + TEXT_SECONDARY + ";";

    public static final String STYLE_TEXT_ACCENT =
            "-fx-text-fill: " + ACCENT + ";";

    public static final String STYLE_TEXT_GREEN =
            "-fx-text-fill: " + GREEN + "; -fx-font-weight: bold;";

    public static final String STYLE_TEXT_RED =
            "-fx-text-fill: " + RED + "; -fx-font-weight: bold;";

    // ── Botones ──────────────────────────────────────────────────────────────
    public static final String STYLE_BTN_PRIMARY =
            "-fx-background-color: " + ACCENT + "; " +
            "-fx-text-fill: #070a10; " +
            "-fx-font-weight: bold; " +
            "-fx-font-size: 13px; " +
            "-fx-background-radius: 8; " +
            "-fx-cursor: hand; " +
            "-fx-padding: 8 18 8 18;";

    public static final String STYLE_BTN_GHOST =
            "-fx-background-color: transparent; " +
            "-fx-text-fill: " + ACCENT + "; " +
            "-fx-font-size: 13px; " +
            "-fx-font-weight: bold; " +
            "-fx-cursor: hand; " +
            "-fx-padding: 4 6 4 6;";

    public static final String STYLE_NAV_BTN =
            "-fx-background-color: transparent; " +
            "-fx-text-fill: " + TEXT_SECONDARY + "; " +
            "-fx-font-size: 14px; " +
            "-fx-alignment: CENTER_LEFT; " +
            "-fx-padding: 11 14 11 14; " +
            "-fx-background-radius: 8; " +
            "-fx-cursor: hand;";

    public static final String STYLE_NAV_BTN_HOVER =
            "-fx-background-color: " + BG_HOVER + "; " +
            "-fx-text-fill: " + TEXT_PRIMARY + "; " +
            "-fx-font-size: 14px; " +
            "-fx-alignment: CENTER_LEFT; " +
            "-fx-padding: 11 14 11 14; " +
            "-fx-background-radius: 8; " +
            "-fx-cursor: hand;";

    // ── Inputs ───────────────────────────────────────────────────────────────
    public static final String STYLE_INPUT =
            "-fx-background-color: #0d131f; " +
            "-fx-text-fill: " + TEXT_PRIMARY + "; " +
            "-fx-border-color: #243044; " +
            "-fx-border-radius: 7; " +
            "-fx-background-radius: 7; " +
            "-fx-padding: 8 12 8 12; " +
            "-fx-prompt-text-fill: " + TEXT_MUTED + ";";

    // ── Scroll ───────────────────────────────────────────────────────────────
    public static final String STYLE_SCROLL =
            "-fx-background: " + BG_DARK + "; " +
            "-fx-background-color: " + BG_DARK + ";";

    // ── Helpers ──────────────────────────────────────────────────────────────
    private Estilos() {}

    /** Aplica la hoja de estilos global a una Scene. */
    public static void aplicarTema(Scene scene) {
        if (scene == null) return;
        URL cssUrl = Estilos.class.getResource(THEME_CSS_PATH);
        if (cssUrl != null) {
            String css = cssUrl.toExternalForm();
            if (!scene.getStylesheets().contains(css)) {
                scene.getStylesheets().add(css);
            }
        }
    }

    /** Aplica la hoja de estilos global a un DialogPane (diálogos y alertas). */
    public static void aplicarTema(DialogPane dialogPane) {
        if (dialogPane == null) return;
        URL cssUrl = Estilos.class.getResource(THEME_CSS_PATH);
        if (cssUrl != null) {
            String css = cssUrl.toExternalForm();
            if (!dialogPane.getStylesheets().contains(css)) {
                dialogPane.getStylesheets().add(css);
            }
        }
    }

    /** Devuelve el estilo de texto correcto según si el valor es positivo o negativo. */
    public static String colorPorValor(double valor) {
        return valor >= 0 ? STYLE_TEXT_GREEN : STYLE_TEXT_RED;
    }

    /** Badge verde/rojo para porcentajes */
    public static String styleBadge(boolean positivo) {
        String bg = positivo ? "rgba(34,197,94,0.14)" : "rgba(239,68,68,0.14)";
        String fg = positivo ? GREEN : RED;
        return "-fx-background-color: " + bg + "; " +
               "-fx-text-fill: " + fg + "; " +
               "-fx-font-size: 12px; " +
               "-fx-font-weight: bold; " +
               "-fx-background-radius: 6; " +
               "-fx-padding: 3 8 3 8;";
    }
}
