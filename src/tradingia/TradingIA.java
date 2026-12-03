package tradingia;

import java.util.Optional;
import java.util.prefs.Preferences;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import javafx.util.Duration;
import tradingia.UI.AvisoBienvenidaDialog;
import tradingia.UI.Estilos;
import tradingia.UI.MenuPrincipal;
import tradingia.UI.PantallaDeCarga;

public class TradingIA extends Application {
    private static final String PREF_OCULTAR_AVISO = "ocultar_aviso_bienvenida";
    private final Preferences prefs = Preferences.userNodeForPackage(TradingIA.class);

    @Override
    public void start(Stage primaryStage) {
        PantallaDeCarga pantallaCarga = new PantallaDeCarga();
        Scene scene = new Scene(pantallaCarga.getRoot(), 1280, 760);
        Estilos.aplicarTema(scene);

        primaryStage.setTitle("TradingIA");
        primaryStage.setMinWidth(980);
        primaryStage.setMinHeight(640);
        primaryStage.setScene(scene);
        primaryStage.show();

        PauseTransition delay = new PauseTransition(Duration.seconds(3));
        delay.setOnFinished(event -> {
            // --- AQUÍ ESTÁ LA CORRECCIÓN ---
            // Ahora le pasamos getHostServices() al crear el Menú Principal.
            // Esto le da al menú el poder de interactuar con el sistema (como abrir un navegador).
            MenuPrincipal menu = new MenuPrincipal(getHostServices());
            scene.setRoot(menu.getRoot());
            primaryStage.setOnCloseRequest(closeEvent -> menu.shutdown());

            Platform.runLater(this::mostrarAvisoBienvenida);
        });

        delay.play();
    }

    private void mostrarAvisoBienvenida() {
        if (prefs.getBoolean(PREF_OCULTAR_AVISO, false)) {
            return;
        }

        AvisoBienvenidaDialog dialogo = new AvisoBienvenidaDialog();
        Optional<ButtonType> resultado = dialogo.showAndWait();

        resultado.ifPresent(tipoBoton -> {
            if (tipoBoton == ButtonType.OK && dialogo.noMostrarMasCheckBox()) {
                prefs.putBoolean(PREF_OCULTAR_AVISO, true);
            }
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}