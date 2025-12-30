package tradingia.UI;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

/**
 * Esta clase representa la pantalla de bienvenida o de carga de la aplicación.
 * Proporciona un panel (BorderPane) que puede ser usado como la raíz de una escena.
 */
public class PantallaDeCarga {

    private final BorderPane root;

    public PantallaDeCarga() {
        // 1. Crear los componentes de la interfaz
        ProgressIndicator indicadorDeCarga = new ProgressIndicator();
        indicadorDeCarga.setPrefSize(80, 80);

        Label etiquetaCargando = new Label("Iniciando TradingIA...");
        etiquetaCargando.setFont(new Font("Arial", 20));

        // 2. Organizar los componentes en un layout vertical
        VBox vbox = new VBox(20); // 20 es el espaciado entre elementos
        vbox.setAlignment(Pos.CENTER); // Centrar el contenido
        vbox.getChildren().addAll(indicadorDeCarga, etiquetaCargando);

        // 3. Usar un BorderPane como el contenedor principal para centrar el VBox
        root = new BorderPane(vbox);
    }

    /**
     * Método para obtener el panel raíz de esta pantalla.
     * Este panel se puede establecer en la escena principal.
     * @return El BorderPane que contiene todos los elementos de la pantalla de carga.
     */
    public BorderPane getRoot() {
        return root;
    }
}       