package tradingia.UI.componentes;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import tradingia.UI.MenuPrincipal;
import tradingia.api.SupabaseService;
import tradingia.modelo.Moneda;

import java.util.List;

public class VistaListaMonedas {
    private final ScrollPane view;
    private final MenuPrincipal menuPrincipal;
    private final SupabaseService supabaseService = new SupabaseService();
    private final VBox content;

    public VistaListaMonedas(MenuPrincipal menuPrincipal) {
        this.menuPrincipal = menuPrincipal;

        content = new VBox(10);
        content.setPadding(new Insets(20));

        // 1. Muestra un mensaje de carga mientras se obtienen los datos
        Label lblCargando = new Label("Cargando monedas ...");
        content.getChildren().add(lblCargando);

        cargarMonedasEnSegundoPlano();

        view = new ScrollPane(content);
        view.setFitToWidth(true);
        view.setStyle("-fx-background-color: transparent;");
    }

    private void cargarMonedasEnSegundoPlano() {
        new Thread(() -> {
            List<Moneda> monedasDesdeDB = supabaseService.getMonedas();
            Platform.runLater(() -> {
                content.getChildren().clear();
                if (monedasDesdeDB.isEmpty()) {
                    content.getChildren().add(new Label("No se encontraron monedas."));
                } else {
                    for (Moneda moneda : monedasDesdeDB) {
                        // PASAMOS AMBOS DATOS AL MÉTODO QUE CREA LA FILA
                        content.getChildren().add(crearFilaMoneda(moneda.getNombre(), moneda.getApiSymbol()));
                    }
                }
            });
        }).start();
    }

    private HBox crearFilaMoneda(String nombre, String apiSymbol) {
        HBox fila = new HBox(10);
        // ... estilos de la fila ...
        fila.setPadding(new Insets(15));
        fila.setAlignment(Pos.CENTER_LEFT);
        fila.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 8;");

        Label lblNombre = new Label(nombre);
        lblNombre.setFont(new Font("Arial Bold", 16));

        Pane spacer = new Pane();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        fila.setOnMouseClicked(event -> {
            // Add a check here before showing the detail view
            if (apiSymbol == null || apiSymbol.trim().isEmpty()) {
                System.err.println("Error: El símbolo de la API para " + nombre + " es nulo. Revisa la base de datos.");
                return; // Don't open the detail view if the symbol is missing
            }
            menuPrincipal.mostrarVistaDetalle(nombre, apiSymbol);
        });
        fila.setCursor(Cursor.HAND);
        fila.getChildren().addAll(lblNombre, spacer);
        return fila;
    }

    public Node getView() {
        return view;
    }
}