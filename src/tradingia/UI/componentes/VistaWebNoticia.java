package tradingia.UI.componentes;

import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import tradingia.UI.Estilos;
import tradingia.UI.MenuPrincipal;

public class VistaWebNoticia {
    private final VBox view;

    public VistaWebNoticia(String url, MenuPrincipal menuPrincipal) {
        view = new VBox(12);
        view.setPadding(new Insets(18));
        view.setStyle("-fx-background-color: " + Estilos.BG_DARK + ";");

        // 1. Botón para regresar a la lista
        Button btnRegresar = new Button("← Volver a la lista de noticias");
        btnRegresar.setStyle(Estilos.STYLE_BTN_GHOST);
        btnRegresar.setCursor(Cursor.HAND);
        btnRegresar.setOnMouseEntered(e -> btnRegresar.setStyle(
            Estilos.STYLE_BTN_GHOST + " -fx-text-fill: " + Estilos.TEXT_PRIMARY + ";"
        ));
        btnRegresar.setOnMouseExited(e -> btnRegresar.setStyle(Estilos.STYLE_BTN_GHOST));
        btnRegresar.setOnAction(e -> menuPrincipal.mostrarVistaListaNoticias());

        // 2. Creamos el componente WebView
        WebView webView = new WebView();
        WebEngine webEngine = webView.getEngine();

        // 3. Indicador de carga
        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.visibleProperty().bind(webEngine.getLoadWorker().runningProperty());

        // 4. Cargamos la URL de la noticia
        webEngine.load(url);

        // Hacemos que el WebView ocupe todo el espacio vertical disponible
        VBox.setVgrow(webView, Priority.ALWAYS);

        view.getChildren().addAll(btnRegresar, progressIndicator, webView);
    }

    public Node getView() {
        return view;
    }
}