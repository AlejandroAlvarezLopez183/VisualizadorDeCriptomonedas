package tradingia;

import java.util.Optional;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import javafx.util.Duration;
import tradingia.UI.AvisoBienvenidaDialog;
import tradingia.UI.MenuPrincipal;
import tradingia.UI.PantallaDeCarga;

public class TradingIA extends Application {

    @Override
    public void start(Stage primaryStage) {
        PantallaDeCarga pantallaCarga = new PantallaDeCarga();
        Scene scene = new Scene(pantallaCarga.getRoot(), 1200, 700); // Aumenté un poco el tamaño

        primaryStage.setTitle("TradingIA");
        primaryStage.setScene(scene);
        primaryStage.show();

        PauseTransition delay = new PauseTransition(Duration.seconds(3));
        delay.setOnFinished(event -> {
            // --- AQUÍ ESTÁ LA CORRECCIÓN ---
            // Ahora le pasamos getHostServices() al crear el Menú Principal.
            // Esto le da al menú el poder de interactuar con el sistema (como abrir un navegador).
            MenuPrincipal menu = new MenuPrincipal(getHostServices());
            scene.setRoot(menu.getRoot());

            Platform.runLater(this::mostrarAvisoBienvenida);
        });

        delay.play();
    }

    private void mostrarAvisoBienvenida() {
        AvisoBienvenidaDialog dialogo = new AvisoBienvenidaDialog();
        Optional<ButtonType> resultado = dialogo.showAndWait();

        // Primero, nos aseguramos de que el diálogo se cerró presionando un botón.
        resultado.ifPresent(tipoBoton -> {
            // Como solo hay un botón (OK), esta condición siempre será cierta si se presiona.
            if (tipoBoton == ButtonType.OK) {
                System.out.println("El usuario cerró el diálogo.");

                // AHORA, consultamos el estado del CheckBox a través de su método.
                if (dialogo.noMostrarMasCheckBox()) {
                    System.out.println("El CheckBox 'No volver a mostrar' FUE seleccionado.");
                    // Aquí guardarías la preferencia del usuario.
                } else {
                    System.out.println("El CheckBox NO fue seleccionado.");
                }
            }
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}