package tradingia.UI.componentes;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import tradingia.UI.Estilos;

public class ComponenteAcercaDe {
    private final VBox view;

    public ComponenteAcercaDe(String nombreMoneda, String apiSymbol) {
        Label titulo = new Label("ℹ  Acerca de " + nombreMoneda);
        titulo.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
            "-fx-font-size: 15px; " +
            "-fx-font-weight: bold;"
        );

        String par = apiSymbol != null ? apiSymbol.replace("USDT", " / USDT") : "";
        Label texto = new Label(
            "Cotización en tiempo real obtenida desde Binance Spot (" + par + "). " +
            "Las señales técnicas utilizan un motor de confluencia que evalúa EMA 9/21, " +
            "MACD (12, 26, 9), RSI 14 (salida de extremos), Bandas de Bollinger (20, 2σ) " +
            "y confirmación de volumen con filtro anti-ruido para mostrar el porcentaje de confianza y el motivo."
        );
        texto.setWrapText(true);
        texto.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_SECONDARY + "; " +
            "-fx-font-size: 13px; " +
            "-fx-line-spacing: 3;"
        );

        view = new VBox(10, titulo, texto);
        view.setPadding(new Insets(18));
        view.setStyle(Estilos.STYLE_SURFACE);
    }

    public VBox getView() {
        return view;
    }
}