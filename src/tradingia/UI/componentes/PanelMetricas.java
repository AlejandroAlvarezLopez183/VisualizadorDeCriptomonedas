package tradingia.UI.componentes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import tradingia.UI.Estilos;

public class PanelMetricas {
    private final HBox view;

    public PanelMetricas() {
        view = new HBox(16);
        view.setPadding(new Insets(4));
        view.setAlignment(Pos.CENTER);

        mostrarCargando();
    }

    private void mostrarCargando() {
        view.getChildren().setAll(
            crearTarjeta("💰  Balance Portafolio", "...", null, true),
            crearTarjeta("📉  Ganancia / Pérdida", "...", null, true),
            crearTarjeta("💱  Tipo de Cambio", "...", null, true),
            crearTarjeta("🏆  Mejor Activo 24h", "...", null, true)
        );
    }

    public void actualizarDatos(double valorTotalMXN, double gananciaTotalMXN, double pctPL,
                                double tasaUsdMxn, String mejorActivo, double mejorCambio24h) {
        boolean plPositivo = gananciaTotalMXN >= 0;
        boolean mejorPositivo = mejorCambio24h >= 0;

        VBox tarjetaBalance = crearTarjeta(
            "💰  Balance Portafolio",
            String.format("$%,.2f MXN", valorTotalMXN),
            null,
            true
        );
        VBox tarjetaPL = crearTarjeta(
            "📊  Ganancia / Pérdida",
            String.format("$%+,.2f MXN", gananciaTotalMXN),
            String.format("%+.2f%%", pctPL),
            plPositivo
        );
        VBox tarjetaCambio = crearTarjeta(
            "💱  USD / MXN",
            String.format("$%.2f MXN", tasaUsdMxn),
            "En vivo",
            true
        );
        VBox tarjetaMejorActivo = crearTarjeta(
            "🏆  Mejor Activo 24h",
            mejorActivo != null ? mejorActivo : "N/A",
            mejorActivo != null ? String.format("%+.2f%%", mejorCambio24h) : null,
            mejorPositivo
        );

        view.getChildren().setAll(tarjetaBalance, tarjetaPL, tarjetaCambio, tarjetaMejorActivo);
    }

    private VBox crearTarjeta(String titulo, String valor, String cambio, boolean positivo) {
        VBox tarjeta = new VBox(6);
        tarjeta.setMinWidth(180);
        tarjeta.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(tarjeta, Priority.ALWAYS);
        tarjeta.setPadding(new Insets(18, 18, 18, 18));
        tarjeta.setStyle(Estilos.STYLE_SURFACE);

        Label lblTitulo = new Label(titulo);
        lblTitulo.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_SECONDARY + "; " +
            "-fx-font-size: 11px; " +
            "-fx-font-weight: bold;"
        );

        Label lblValor = new Label(valor);
        lblValor.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
            "-fx-font-size: 20px; " +
            "-fx-font-weight: bold; " +
            "-fx-font-family: 'Segoe UI', Arial, sans-serif;"
        );

        tarjeta.getChildren().addAll(lblTitulo, lblValor);

        if (cambio != null) {
            Label lblCambio = new Label(cambio);
            lblCambio.setStyle(Estilos.styleBadge(positivo));
            tarjeta.getChildren().add(lblCambio);
        }

        // Efecto hover
        tarjeta.setOnMouseEntered(e -> tarjeta.setStyle(
            Estilos.STYLE_SURFACE.replace(Estilos.BG_SURFACE, Estilos.BG_CARD)
        ));
        tarjeta.setOnMouseExited(e -> tarjeta.setStyle(Estilos.STYLE_SURFACE));

        return tarjeta;
    }

    public HBox getView() {
        return view;
    }
}