package tradingia.UI;

import javafx.application.HostServices;
import javafx.scene.Node;
import javafx.scene.layout.BorderPane;
import tradingia.UI.componentes.BarraSuperior;
import tradingia.UI.componentes.PanelNavegacion;
import tradingia.UI.componentes.VistaDetalleMoneda;
import tradingia.UI.componentes.VistaHome;
import tradingia.UI.componentes.VistaListaMonedas;
import tradingia.UI.componentes.VistaListaNoticias;
import tradingia.UI.componentes.VistaPortafolio;
import tradingia.UI.componentes.VistaWebNoticia;
import tradingia.api.AppContext;

public class MenuPrincipal {
    private final BorderPane root;
    private final HostServices hostServices;
    private final AppContext appContext;
    private Runnable onDisposeVistaActual;

    public MenuPrincipal(HostServices hostServices) {
        this.hostServices = hostServices;
        this.appContext = new AppContext();
        this.root = new BorderPane();
        root.setStyle(Estilos.STYLE_ROOT);

        BarraSuperior barraSuperior = new BarraSuperior();
        PanelNavegacion panelNavegacion = new PanelNavegacion(this);

        root.setTop(barraSuperior.getView());
        root.setLeft(panelNavegacion.getView());

        mostrarVistaHome();
    }

    private void cambiarVista(Node nuevaVista, Runnable onDispose) {
        disposeVistaActual();
        this.onDisposeVistaActual = onDispose;
        root.setCenter(nuevaVista);
    }

    public void disposeVistaActual() {
        if (onDisposeVistaActual != null) {
            onDisposeVistaActual.run();
            onDisposeVistaActual = null;
        }
    }

    public void shutdown() {
        disposeVistaActual();
        appContext.shutdown();
    }

    public AppContext getAppContext() {
        return appContext;
    }

    public HostServices getHostServices() {
        return hostServices;
    }

    public void mostrarVistaHome() {
        VistaHome vistaHome = new VistaHome(this, appContext);
        cambiarVista(vistaHome.getView(), vistaHome::dispose);
    }

    public void mostrarVistaWebNoticia(String url) {
        VistaWebNoticia vistaWeb = new VistaWebNoticia(url, this);
        cambiarVista(vistaWeb.getView(), null);
    }

    public void mostrarVistaPortafolio() {
        VistaPortafolio vistaPortafolio = new VistaPortafolio(appContext);
        cambiarVista(vistaPortafolio.getView(), vistaPortafolio::dispose);
    }

    public void mostrarVistaListaMonedas() {
        VistaListaMonedas vistaLista = new VistaListaMonedas(this, appContext);
        cambiarVista(vistaLista.getView(), null);
    }

    public void mostrarVistaDetalle(String nombreMoneda, String apiSymbol) {
        VistaDetalleMoneda vistaDetalle = new VistaDetalleMoneda(nombreMoneda, apiSymbol, this, appContext);
        cambiarVista(vistaDetalle.getView(), vistaDetalle::dispose);
    }

    public void mostrarVistaListaNoticias() {
        VistaListaNoticias vistaNoticias = new VistaListaNoticias(this, appContext);
        cambiarVista(vistaNoticias.getView(), null);
    }

    public BorderPane getRoot() {
        return root;
    }
}