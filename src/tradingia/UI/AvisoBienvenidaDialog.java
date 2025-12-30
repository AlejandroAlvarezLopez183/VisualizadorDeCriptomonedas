package tradingia.UI;

import javafx.geometry.Insets;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

/**
 * Representa un cuadro de diálogo de bienvenida personalizado.
 * Se muestra al usuario la primera vez que entra al menú principal.
 */
public class AvisoBienvenidaDialog extends Dialog<ButtonType> {

    // Hacemos el CheckBox un campo público para poder leer su estado desde fuera
    public CheckBox noMostrarMasCheckBox;

    public AvisoBienvenidaDialog() {
        setTitle("Aviso Importante");

        DialogPane dialogPane = getDialogPane();
        dialogPane.setHeaderText("¡Bienvenido a TradingIA!");

        // --- ÁREA DE CONTENIDO PERSONALIZADA ---

        // 1. Creamos el texto y habilitamos el ajuste automático (wrapping)
        Label contentLabel = new Label(
            "Esta es una versión de desarrollo.\n\n" +
            "Recuerda que las operaciones de trading conllevan riesgos significativos. " +
            "Utiliza esta herramienta con precaución y bajo tu propia responsabilidad."
        );
        contentLabel.setWrapText(true);

        // 2. Creamos el CheckBox
        noMostrarMasCheckBox = new CheckBox("No volver a mostrar");

        // 3. Creamos nuestro panel de diseño
        BorderPane contentPane = new BorderPane();
        contentPane.setPadding(new Insets(10));
        contentPane.setCenter(contentLabel); // El texto va en el centro
        contentPane.setBottom(noMostrarMasCheckBox); // El CheckBox va abajo a la izquierda

        // 4. Establecemos nuestro panel como el contenido del diálogo
        dialogPane.setContent(contentPane);

        // --- FIN DEL ÁREA PERSONALIZADA ---

        // Añadimos solo el botón OK a la barra de botones inferior
        dialogPane.getButtonTypes().add(ButtonType.OK);
    }

    public boolean noMostrarMasCheckBox() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
}