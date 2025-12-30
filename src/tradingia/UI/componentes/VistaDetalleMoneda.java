package tradingia.UI.componentes;

import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import tradingia.UI.MenuPrincipal;

public class VistaDetalleMoneda {
    private final ScrollPane view;
    private final String symbolApi; // La variable se mantiene
    private final VBox contenedorGrafica;
    private ComponenteGrafica graficaActual;

    // EL CONSTRUCTOR AHORA RECIBE EL SÍMBOLO DE LA API
    public VistaDetalleMoneda(String nombreMoneda, String apiSymbol, MenuPrincipal menuPrincipal) {
        // YA NO SE USA EL MÉTODO, ASIGNAMOS EL SÍMBOLO DIRECTAMENTE
        this.symbolApi = apiSymbol;
        this.contenedorGrafica = new VBox();

        ComponenteBalance balance = new ComponenteBalance(this);
        ComponenteAcercaDe acercaDe = new ComponenteAcercaDe();
        Button btnRegresar = new Button("← Regresar a la lista");

        btnRegresar.setStyle("-fx-background-color: transparent; -fx-font-size: 14px; -fx-text-fill: #2980b9;");
        btnRegresar.setCursor(Cursor.HAND);
        btnRegresar.setOnAction(e -> {
            if (graficaActual != null) {
                graficaActual.stopTimeline();
            }
            menuPrincipal.mostrarVistaListaMonedas();
        });

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        content.getChildren().addAll(btnRegresar, contenedorGrafica, balance.getView(), acercaDe.getView());

        actualizarGrafica("1H");

        view = new ScrollPane(content);
        view.setFitToWidth(true);
        view.setStyle("-fx-background-color: transparent;");
    }

    public void actualizarGrafica(String periodoBoton) {
        if (graficaActual != null) {
            graficaActual.stopTimeline();
        }
        graficaActual = new ComponenteGrafica(this.symbolApi, periodoBoton);
        contenedorGrafica.getChildren().clear();
        contenedorGrafica.getChildren().add(graficaActual.getView());
    }

    // *** ELIMINA ESTE MÉTODO POR COMPLETO ***
    // private String getSymbolFromName(String nombreMoneda) { ... }

    public Node getView() {
        return view;
    }
}