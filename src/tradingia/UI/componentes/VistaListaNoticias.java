package tradingia.UI.componentes;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import tradingia.UI.MenuPrincipal;
import tradingia.api.NewsService;
import tradingia.modelo.Articulo;

import java.util.List;

public class VistaListaNoticias {
    private final ScrollPane view;
    private final MenuPrincipal menuPrincipal;
    // 1. Instanciamos el servicio de noticias y el contenedor principal como variables de la clase
    private final NewsService newsService = new NewsService();
    private final VBox content;

    public VistaListaNoticias(MenuPrincipal menuPrincipal) {
        this.menuPrincipal = menuPrincipal;

        content = new VBox(15);
        content.setPadding(new Insets(20));

        Label tituloGeneral = new Label("Últimas Noticias del Mercado");
        tituloGeneral.setFont(new Font("Arial Bold", 22));
        content.getChildren().add(tituloGeneral);

        // 2. Llamamos al método que carga las noticias reales desde la API
        cargarNoticiasEnSegundoPlano();

        view = new ScrollPane(content);
        view.setFitToWidth(true);
        view.setStyle("-fx-background-color: transparent;");
    }

    private void cargarNoticiasEnSegundoPlano() {
        content.getChildren().add(new Label("Cargando noticias..."));
        new Thread(() -> {
            List<Articulo> articulos = newsService.getCryptoNews();
            Platform.runLater(() -> {
                content.getChildren().clear(); // Limpia el "cargando..."
                content.getChildren().add(new Label("Últimas Noticias del Mercado"));
                for (Articulo articulo : articulos) {
                    // Solo hay un método crearTarjetaNoticia, que usa el modelo 'Articulo'
                    content.getChildren().add(crearTarjetaNoticia(articulo));
                }
            });
        }).start();
    }

    private Node crearTarjetaNoticia(Articulo articulo) {
        VBox tarjeta = new VBox(8);
        // ... estilos de la tarjeta ...
        tarjeta.setPadding(new Insets(15));
        tarjeta.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 8;");

        Label lblTitulo = new Label(articulo.getTitle());
        // ... estilos del título ...
        lblTitulo.setFont(new Font("Arial Bold", 18));
        lblTitulo.setWrapText(true);

        String descripcion = articulo.getDescription() != null ? articulo.getDescription() : "No hay descripción disponible.";
        Label lblResumen = new Label(descripcion);
        lblResumen.setWrapText(true);

        tarjeta.getChildren().addAll(lblTitulo, lblResumen);

        tarjeta.setCursor(Cursor.HAND);
        tarjeta.setOnMouseClicked(event -> {
            // --- AQUÍ ESTÁ EL CAMBIO ---
            // En lugar de abrir el navegador externo, llamamos al nuevo método
            // para mostrar la vista web integrada.
            System.out.println("Mostrando noticia en la app: " + articulo.getUrl());
            menuPrincipal.mostrarVistaWebNoticia(articulo.getUrl());
        });

        return tarjeta;
    }

    public Node getView() {
        return view;
    }
}