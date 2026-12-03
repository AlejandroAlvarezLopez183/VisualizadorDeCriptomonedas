package tradingia.UI;

import javafx.geometry.Insets;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Cuadro de diálogo de bienvenida con tema dark mode.
 */
public class AvisoBienvenidaDialog extends Dialog<ButtonType> {

    private final CheckBox chkNoMostrarMas;

    public AvisoBienvenidaDialog() {
        setTitle("TradingIA — Aviso Importante");

        DialogPane dialogPane = getDialogPane();
        Estilos.aplicarTema(dialogPane);
        dialogPane.setHeaderText("¡Bienvenido a TradingIA! 🚀");

        // ── Estilos del diálogo ──────────────────────────────────────────────
        dialogPane.setStyle(
            "-fx-background-color: " + Estilos.BG_SURFACE + "; " +
            "-fx-border-color: " + Estilos.BORDER + "; " +
            "-fx-border-width: 1;"
        );

        // Header
        Label header = (Label) dialogPane.lookup(".header-panel .label");

        // ── Contenido ────────────────────────────────────────────────────────
        Label lblTexto = new Label(
            "Esta es una versión de desarrollo.\n\n" +
            "Recuerda que las operaciones de trading conllevan riesgos " +
            "significativos. Utiliza esta herramienta con precaución y " +
            "bajo tu propia responsabilidad."
        );
        lblTexto.setWrapText(true);
        lblTexto.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
            "-fx-font-size: 13px;"
        );

        chkNoMostrarMas = new CheckBox("No volver a mostrar");
        chkNoMostrarMas.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_SECONDARY + ";"
        );

        VBox contentPane = new VBox(16, lblTexto, chkNoMostrarMas);
        contentPane.setPadding(new Insets(10, 0, 6, 0));

        dialogPane.setContent(contentPane);
        dialogPane.getButtonTypes().add(ButtonType.OK);

        // Estilizar el botón OK después de que se agregue
        dialogPane.lookupButton(ButtonType.OK).setStyle(Estilos.STYLE_BTN_PRIMARY);
    }

    /**
     * Retorna true si el usuario marcó "No volver a mostrar".
     */
    public boolean noMostrarMasCheckBox() {
        return chkNoMostrarMas.isSelected();
    }
}