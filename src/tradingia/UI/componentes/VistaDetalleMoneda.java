package tradingia.UI.componentes;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import tradingia.UI.Estilos;
import tradingia.UI.MenuPrincipal;
import tradingia.api.AppContext;
import tradingia.api.BinanceService;

import java.util.Locale;

public class VistaDetalleMoneda {
    private final ScrollPane view;
    private final String symbolApi;
    private final AppContext appContext;
    private final VBox contenedorGrafica;
    private ComponenteGrafica graficaActual;

    public VistaDetalleMoneda(String nombreMoneda, String apiSymbol, MenuPrincipal menuPrincipal, AppContext appContext) {
        this.symbolApi = apiSymbol;
        this.appContext = appContext;
        this.contenedorGrafica = new VBox();
        this.contenedorGrafica.setMinWidth(0);

        // ── Botón regresar ────────────────────────────────────────────────────
        Button btnRegresar = new Button("← Regresar a Mercado");
        btnRegresar.setStyle(Estilos.STYLE_BTN_GHOST);
        btnRegresar.setCursor(Cursor.HAND);
        btnRegresar.setOnMouseEntered(e -> btnRegresar.setStyle(
            Estilos.STYLE_BTN_GHOST + " -fx-text-fill: " + Estilos.TEXT_PRIMARY + ";"
        ));
        btnRegresar.setOnMouseExited(e -> btnRegresar.setStyle(Estilos.STYLE_BTN_GHOST));
        btnRegresar.setOnAction(e -> {
            dispose();
            menuPrincipal.mostrarVistaListaMonedas();
        });

        // ── Título + Estadísticas 24h en vivo ─────────────────────────────────
        Label lblNombre = new Label(nombreMoneda);
        lblNombre.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
            "-fx-font-size: 24px; " +
            "-fx-font-weight: bold;"
        );

        Label lblSymbol = new Label(apiSymbol != null ? apiSymbol.replace("USDT", "") + " / USDT" : "");
        lblSymbol.setStyle(
            "-fx-background-color: rgba(0,212,170,0.12); " +
            "-fx-text-fill: " + Estilos.ACCENT + "; " +
            "-fx-font-size: 12px; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 6; " +
            "-fx-padding: 3 8 3 8;"
        );

        Label lblPrecio = new Label("...");
        lblPrecio.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
            "-fx-font-size: 24px; " +
            "-fx-font-weight: bold;"
        );

        Label lblCambio = new Label("");
        lblCambio.setVisible(false);

        Pane spacer = new Pane();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label lblHigh = new Label("—");
        Label lblLow  = new Label("—");
        Label lblVol  = new Label("—");
        HBox statsBox = new HBox(22,
            crearStat("MÁX 24H", lblHigh),
            crearStat("MÍN 24H", lblLow),
            crearStat("VOLUMEN 24H", lblVol)
        );
        statsBox.setAlignment(Pos.CENTER_RIGHT);

        HBox header = new HBox(14, lblNombre, lblSymbol, lblPrecio, lblCambio, spacer, statsBox);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(16, 20, 16, 20));
        header.setStyle(Estilos.STYLE_SURFACE);

        cargarTicker24hAsync(lblPrecio, lblCambio, lblHigh, lblLow, lblVol);

        ComponenteBalance balance = new ComponenteBalance(this);
        ComponenteAcercaDe acercaDe = new ComponenteAcercaDe(nombreMoneda, apiSymbol);

        VBox content = new VBox(16, btnRegresar, header, balance.getView(), contenedorGrafica, acercaDe.getView());
        content.setMinWidth(0);
        content.setPadding(new Insets(24));
        content.setStyle("-fx-background-color: " + Estilos.BG_DARK + ";");

        actualizarGrafica("1H");

        view = new ScrollPane(content);
        view.setFitToWidth(true);
        view.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        view.setStyle(Estilos.STYLE_SCROLL);
    }

    private VBox crearStat(String titulo, Label valorLabel) {
        Label lblTitulo = new Label(titulo);
        lblTitulo.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_MUTED + "; " +
            "-fx-font-size: 10px; " +
            "-fx-font-weight: bold;"
        );
        valorLabel.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
            "-fx-font-size: 13px; " +
            "-fx-font-weight: bold;"
        );
        VBox box = new VBox(2, lblTitulo, valorLabel);
        box.setAlignment(Pos.CENTER_RIGHT);
        return box;
    }

    private void cargarTicker24hAsync(Label lblPrecio, Label lblCambio, Label lblHigh, Label lblLow, Label lblVol) {
        appContext.getExecutor().submit(() -> {
            BinanceService.Ticker24h ticker = appContext.getBinanceService().getTicker24h(symbolApi);
            if (ticker == null) return;
            Platform.runLater(() -> {
                lblPrecio.setText(formatearPrecio(ticker.getLastPrice()));
                lblCambio.setText(String.format(Locale.US, "%+.2f%%", ticker.getPriceChangePercent()));
                lblCambio.setStyle(Estilos.styleBadge(ticker.getPriceChangePercent() >= 0));
                lblCambio.setVisible(true);
                lblHigh.setText(formatearPrecio(ticker.getHighPrice()));
                lblLow.setText(formatearPrecio(ticker.getLowPrice()));
                lblVol.setText(formatearVolumen(ticker.getQuoteVolume()));
            });
        });
    }

    private String formatearPrecio(double precio) {
        if (precio >= 1.0) return String.format(Locale.US, "$%,.2f", precio);
        if (precio >= 0.01) return String.format(Locale.US, "$%.4f", precio);
        return String.format(Locale.US, "$%.8f", precio);
    }

    private String formatearVolumen(double vol) {
        if (vol >= 1_000_000_000) return String.format(Locale.US, "$%.2fB", vol / 1_000_000_000.0);
        if (vol >= 1_000_000)     return String.format(Locale.US, "$%.2fM", vol / 1_000_000.0);
        if (vol >= 1_000)         return String.format(Locale.US, "$%.1fK", vol / 1_000.0);
        return String.format(Locale.US, "$%.0f", vol);
    }

    public void actualizarGrafica(String periodoBoton) {
        boolean usarVelas = graficaActual != null && graficaActual.isModoVelas();
        if (graficaActual != null) graficaActual.stopTimeline();
        graficaActual = new ComponenteGrafica(this.symbolApi, periodoBoton, appContext, usarVelas);
        contenedorGrafica.getChildren().setAll(graficaActual.getView());
    }

    public void dispose() {
        if (graficaActual != null) {
            graficaActual.stopTimeline();
        }
    }

    public Node getView() { return view; }
}