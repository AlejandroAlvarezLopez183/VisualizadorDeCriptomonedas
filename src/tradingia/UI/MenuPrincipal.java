package tradingia.UI;
import tradingia.UI.componentes.VistaWebNoticia;
import javafx.application.HostServices; // <-- 1. AÑADE ESTE IMPORT
import javafx.scene.layout.BorderPane;
import tradingia.UI.componentes.BarraSuperior;
import tradingia.UI.componentes.PanelNavegacion;
import tradingia.UI.componentes.VistaDetalleMoneda;
import tradingia.UI.componentes.VistaHome;
import tradingia.UI.componentes.VistaListaMonedas;
import tradingia.UI.componentes.VistaListaNoticias;
import tradingia.UI.componentes.VistaPortafolio;

public class MenuPrincipal {
    private final BorderPane root;
    private final HostServices hostServices; // <-- 2. AÑADE ESTA PROPIEDAD

    // 3. MODIFICA EL CONSTRUCTOR PARA RECIBIR HostServices
    public MenuPrincipal(HostServices hostServices) {
        this.hostServices = hostServices; // Guarda la referencia
        this.root = new BorderPane();
        root.setStyle("-fx-background-color: #bdc3c7;");

        BarraSuperior barraSuperior = new BarraSuperior();
        PanelNavegacion panelNavegacion = new PanelNavegacion(this);

        root.setTop(barraSuperior.getView());
        root.setLeft(panelNavegacion.getView());

        mostrarVistaHome();
    }

    // 4. AÑADE ESTE MÉTODO PARA QUE OTRAS CLASES PUEDAN USARLO
    public HostServices getHostServices() {
        return hostServices;
    }

    public void mostrarVistaHome() {
        VistaHome vistaHome = new VistaHome();
        root.setCenter(vistaHome.getView());
    }
    public void mostrarVistaWebNoticia(String url) {
        VistaWebNoticia vistaWeb = new VistaWebNoticia(url, this);
        root.setCenter(vistaWeb.getView());
    }
    public void mostrarVistaPortafolio() {
        VistaPortafolio vistaPortafolio = new VistaPortafolio();
        root.setCenter(vistaPortafolio.getView());
    }

    public void mostrarVistaListaMonedas() {
        VistaListaMonedas vistaLista = new VistaListaMonedas(this);
        root.setCenter(vistaLista.getView());
    }

    public void mostrarVistaDetalle(String nombreMoneda, String apiSymbol) {
        VistaDetalleMoneda vistaDetalle = new VistaDetalleMoneda(nombreMoneda, apiSymbol, this);
        root.setCenter(vistaDetalle.getView());
    }

    public void mostrarVistaListaNoticias() {
        VistaListaNoticias vistaNoticias = new VistaListaNoticias(this);
        root.setCenter(vistaNoticias.getView());
    }

    // El método mostrarVistaDetalleNoticia ya no es necesario y se ha eliminado

    public BorderPane getRoot() {
        return root;
    }
}