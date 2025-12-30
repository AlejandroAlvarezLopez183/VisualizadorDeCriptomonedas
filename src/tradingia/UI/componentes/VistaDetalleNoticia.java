package tradingia.UI.componentes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import tradingia.UI.MenuPrincipal;
import tradingia.modelo.Noticia;

public class VistaDetalleNoticia {
    private final ScrollPane view;

    // <-- ASEGÚRATE DE QUE TU CONSTRUCTOR SE VEA EXACTAMENTE ASÍ
   public VistaDetalleNoticia(Noticia noticia, MenuPrincipal menuPrincipal) {
    VBox content = new VBox(15);
    content.setPadding(new Insets(20));

    Button btnRegresar = new Button("← Volver a la lista de noticias");
    btnRegresar.setStyle("-fx-background-color: transparent; -fx-font-size: 14px; -fx-text-fill: #2980b9;");
    btnRegresar.setCursor(Cursor.HAND);
    
    // AQUÍ ESTÁ EL CAMBIO: LLAMAMOS AL MÉTODO CON EL NOMBRE ESTANDARIZADO
    btnRegresar.setOnAction(e -> menuPrincipal.mostrarVistaListaNoticias());

    // ... el resto del código del constructor sigue igual ...
    Label lblTitulo = new Label(noticia.getTitulo());
    lblTitulo.setFont(new Font("Arial Bold", 24));
    lblTitulo.setWrapText(true);

    Label lblFuenteFecha = new Label(noticia.getFuente() + " - " + noticia.getFecha());
    lblFuenteFecha.setStyle("-fx-text-fill: #7f8c8d;");

    Label lblCuerpo = new Label(noticia.getCuerpo());
    lblCuerpo.setWrapText(true);
    lblCuerpo.setLineSpacing(5);

    Label lblTagsTitulo = new Label("Temas relacionados:");
    lblTagsTitulo.setFont(new Font("Arial Bold", 16));
    HBox tagsContainer = new HBox(10);
    tagsContainer.setAlignment(Pos.CENTER_LEFT);
    for (String tag : noticia.getTags()) {
        Label lblTag = new Label(tag);
        lblTag.setPadding(new Insets(5, 10, 5, 10));
        lblTag.setStyle("-fx-background-color: #5d6d7e; -fx-text-fill: white; -fx-background-radius: 15;");
        lblTag.setCursor(Cursor.HAND);
        lblTag.setOnMouseClicked(e -> System.out.println("Navegando al tema: " + tag));
        tagsContainer.getChildren().add(lblTag);
    }

    content.getChildren().addAll(btnRegresar, lblTitulo, lblFuenteFecha, lblCuerpo, lblTagsTitulo, tagsContainer);

    view = new ScrollPane(content);
    view.setFitToWidth(true);
    view.setStyle("-fx-background-color: transparent;");
}
    public Node getView() {
        return view;
    }
}