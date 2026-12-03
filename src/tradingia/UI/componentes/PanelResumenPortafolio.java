package tradingia.UI.componentes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import tradingia.UI.Estilos;

import java.util.List;

public class PanelResumenPortafolio {
    private final HBox view;

    public PanelResumenPortafolio(List<TablaActivosPortafolio.ActivoAgregado> activos) {
        view = new HBox(16);
        view.setPadding(new Insets(4));
        view.setAlignment(Pos.CENTER);

        // ── Cálculos ──────────────────────────────────────────────────────────
        double valorTotal = 0;
        double gananciaTotal = 0;
        TablaActivosPortafolio.ActivoAgregado mejorActivo = null;

        for (TablaActivosPortafolio.ActivoAgregado a : activos) {
            valorTotal   += a.getValorActualMXN();
            gananciaTotal += a.getGananciaPerdidaNumericaMXN();
            if (mejorActivo == null ||
                a.getGananciaPerdidaNumericaMXN() > mejorActivo.getGananciaPerdidaNumericaMXN()) {
                mejorActivo = a;
            }
        }

        double costoTotal = valorTotal - gananciaTotal;
        double pct = (costoTotal > 0) ? (gananciaTotal / costoTotal) * 100 : 0;
        boolean pctPos = pct >= 0;

        String nombreMejor = "N/A";
        String gananciaMejor = "$0.00";
        if (mejorActivo != null && mejorActivo.getGananciaPerdidaNumericaMXN() > 0) {
            nombreMejor  = mejorActivo.getNombre();
            gananciaMejor = String.format("+%.2f MXN", mejorActivo.getGananciaPerdidaNumericaMXN());
        }

        // ── Tarjetas ──────────────────────────────────────────────────────────
        VBox tarjetaValor  = crearTarjeta(
            "💼  Valor Total del Portafolio",
            String.format("$%,.2f MXN", valorTotal), null, true
        );
        VBox tarjetaPL = crearTarjeta(
            "📊  Ganancia/Pérdida Total",
            String.format("$%+,.2f MXN", gananciaTotal),
            String.format("%+.2f%%", pct), pctPos
        );
        VBox tarjetaMejor  = crearTarjeta(
            "🏆  Mejor Activo",
            nombreMejor, gananciaMejor, true
        );

        view.getChildren().addAll(tarjetaValor, tarjetaPL, tarjetaMejor);
    }

    private VBox crearTarjeta(String titulo, String valor, String extra, boolean positivo) {
        VBox t = new VBox(6);
        t.setMinWidth(200);
        t.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(t, Priority.ALWAYS);
        t.setPadding(new Insets(18, 18, 18, 18));
        t.setStyle(Estilos.STYLE_SURFACE);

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
            "-fx-font-weight: bold;"
        );

        t.getChildren().addAll(lblTitulo, lblValor);

        if (extra != null && !extra.isEmpty()) {
            Label lblExtra = new Label(extra);
            lblExtra.setStyle(Estilos.styleBadge(positivo));
            t.getChildren().add(lblExtra);
        }

        t.setOnMouseEntered(e -> t.setStyle(
            Estilos.STYLE_SURFACE.replace(Estilos.BG_SURFACE, Estilos.BG_CARD)
        ));
        t.setOnMouseExited(e -> t.setStyle(Estilos.STYLE_SURFACE));

        return t;
    }

    public HBox getView() { return view; }
}