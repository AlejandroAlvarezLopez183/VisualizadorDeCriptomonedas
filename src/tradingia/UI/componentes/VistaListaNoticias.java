package tradingia.UI.componentes;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import tradingia.UI.Estilos;
import tradingia.UI.MenuPrincipal;
import tradingia.api.AppContext;
import tradingia.api.NewsService;
import tradingia.modelo.Articulo;

import java.util.List;

public class VistaListaNoticias {
    private final ScrollPane view;
    private final MenuPrincipal menuPrincipal;
    private final AppContext appContext;
    private final NewsService newsService;
    private final VBox content;

    public VistaListaNoticias(MenuPrincipal menuPrincipal, AppContext appContext) {
        this.menuPrincipal = menuPrincipal;
        this.appContext = appContext;
        this.newsService = appContext.getNewsService();

        content = new VBox(12);
        content.setPadding(new Insets(24));
        content.setStyle("-fx-background-color: " + Estilos.BG_DARK + ";");

        Label lblTitulo = new Label("📰  Últimas Noticias del Mercado");
        lblTitulo.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
            "-fx-font-size: 20px; " +
            "-fx-font-weight: bold;"
        );
        content.getChildren().add(lblTitulo);

        Label lblCargando = new Label("⏳  Cargando noticias...");
        lblCargando.setStyle("-fx-text-fill: " + Estilos.TEXT_SECONDARY + "; -fx-font-size: 13px;");
        content.getChildren().add(lblCargando);

        cargarNoticiasEnSegundoPlano();

        view = new ScrollPane(content);
        view.setFitToWidth(true);
        view.setStyle(Estilos.STYLE_SCROLL);
    }

    private void cargarNoticiasEnSegundoPlano() {
        appContext.getExecutor().submit(() -> {
            List<Articulo> articulos = newsService.getCryptoNews();
            Platform.runLater(() -> {
                content.getChildren().clear();

                Label lblTitulo = new Label("📰  Últimas Noticias del Mercado");
                lblTitulo.setStyle(
                    "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
                    "-fx-font-size: 20px; " +
                    "-fx-font-weight: bold;"
                );
                content.getChildren().add(lblTitulo);

                if (articulos.isEmpty()) {
                    Label vacio = new Label("No se pudieron cargar noticias. Verifica tu variable NEWS_API_KEY o tu conexión.");
                    vacio.setStyle("-fx-text-fill: " + Estilos.TEXT_SECONDARY + ";");
                    content.getChildren().add(vacio);
                } else {
                    for (Articulo a : articulos) {
                        content.getChildren().add(crearTarjeta(a));
                    }
                }
            });
        });
    }

    private Node crearTarjeta(Articulo articulo) {
        // Badge "CRYPTO NEWS"
        Label lblBadge = new Label("CRYPTO NEWS");
        lblBadge.setStyle(
            "-fx-background-color: rgba(0,212,170,0.12); " +
            "-fx-text-fill: " + Estilos.ACCENT + "; " +
            "-fx-font-size: 9px; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 3; " +
            "-fx-padding: 2 6 2 6;"
        );

        Label lblTitulo = new Label(articulo.getTitle());
        lblTitulo.setWrapText(true);
        lblTitulo.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
            "-fx-font-size: 15px; " +
            "-fx-font-weight: bold;"
        );

        String desc = articulo.getDescription() != null
            ? articulo.getDescription()
            : "Sin descripción disponible.";
        Label lblDesc = new Label(desc);
        lblDesc.setWrapText(true);
        lblDesc.setStyle("-fx-text-fill: " + Estilos.TEXT_SECONDARY + "; -fx-font-size: 12px;");

        Label lblLeer = new Label("Leer más →");
        lblLeer.setStyle(Estilos.STYLE_TEXT_ACCENT + " -fx-font-size: 12px;");

        VBox tarjeta = new VBox(8, lblBadge, lblTitulo, lblDesc, lblLeer);
        tarjeta.setPadding(new Insets(16));
        tarjeta.setStyle(
            "-fx-background-color: " + Estilos.BG_SURFACE + "; " +
            "-fx-background-radius: 10; " +
            "-fx-border-radius: 10; " +
            "-fx-border-width: 0 0 0 3; " +
            "-fx-border-color: " + Estilos.ACCENT_DIM + ";"
        );

        tarjeta.setCursor(Cursor.HAND);
        tarjeta.setOnMouseEntered(e -> tarjeta.setStyle(
            "-fx-background-color: " + Estilos.BG_CARD + "; " +
            "-fx-background-radius: 10; " +
            "-fx-border-radius: 10; " +
            "-fx-border-width: 0 0 0 3; " +
            "-fx-border-color: " + Estilos.ACCENT + ";"
        ));
        tarjeta.setOnMouseExited(e -> tarjeta.setStyle(
            "-fx-background-color: " + Estilos.BG_SURFACE + "; " +
            "-fx-background-radius: 10; " +
            "-fx-border-radius: 10; " +
            "-fx-border-width: 0 0 0 3; " +
            "-fx-border-color: " + Estilos.ACCENT_DIM + ";"
        ));
        tarjeta.setOnMouseClicked(e -> menuPrincipal.mostrarVistaWebNoticia(articulo.getUrl()));

        return tarjeta;
    }

    public Node getView() { return view; }
}