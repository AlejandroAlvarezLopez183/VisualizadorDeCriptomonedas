package tradingia.UI.componentes;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class ComponenteAcercaDe {
    private final VBox view;

    public ComponenteAcercaDe() {
        Label titulo = new Label("Acerca de");
        titulo.setFont(new Font("Arial Bold", 18));
        
        Label texto = new Label("Aquí va el texto descriptivo del activo o información relevante. " +
                                "Este contenedor de texto puede llenarse con datos de una API o " +
                                "información estática del proyecto.");
        texto.setWrapText(true);

        view = new VBox(10, titulo, texto);
        view.setPadding(new Insets(10));
        view.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 5;");
    }

    public VBox getView() {
        return view;
    }
}