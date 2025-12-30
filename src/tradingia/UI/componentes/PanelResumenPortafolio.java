package tradingia.UI.componentes;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.util.List;

public class PanelResumenPortafolio {
    private final HBox view;

    public PanelResumenPortafolio(List<TablaActivosPortafolio.ActivoAgregado> activos) {
        view = new HBox(20);
        view.setPadding(new Insets(10));
        view.setAlignment(Pos.CENTER);

        // --- Lógica de Cálculo ---
        double valorTotal = 0;
        double gananciaTotal = 0;
        TablaActivosPortafolio.ActivoAgregado mejorActivo = null;

        for (TablaActivosPortafolio.ActivoAgregado activo : activos) {
            valorTotal += activo.getValorActualMXN();
            gananciaTotal += activo.getGananciaPerdidaNumericaMXN();
            if (mejorActivo == null || activo.getGananciaPerdidaNumericaMXN() > mejorActivo.getGananciaPerdidaNumericaMXN()) {
                mejorActivo = activo;
            }
        }

        double costoTotal = valorTotal - gananciaTotal;
        double porcentajeGananciaTotal = (costoTotal > 0) ? (gananciaTotal / costoTotal) * 100 : 0;
        String gananciaTotalStr = String.format("%+.2f%% %s", porcentajeGananciaTotal, porcentajeGananciaTotal >= 0 ? "Verde" : "Rojo");

        String nombreMejorActivo = "N/A";
        String gananciaMejorActivo = "$0.00";
        if (mejorActivo != null && mejorActivo.getGananciaPerdidaNumericaMXN() > 0) {
            nombreMejorActivo = mejorActivo.getNombre();
            gananciaMejorActivo = String.format("+%.2f", mejorActivo.getGananciaPerdidaNumericaMXN());
        }

        // --- Creación de Widgets ---
        VBox tarjetaValor = crearTarjeta("Valor Total del Portafolio (MXN)", String.format("$%,.2f", valorTotal), "");
        VBox tarjetaPL = crearTarjeta("Ganancia/Pérdida Total (MXN)", String.format("$%+.2f", gananciaTotal), gananciaTotalStr);
        VBox tarjetaMejorActivo = crearTarjeta("Mejor Activo", nombreMejorActivo, gananciaMejorActivo);

        view.getChildren().addAll(tarjetaValor, tarjetaPL, tarjetaMejorActivo);
    }

    private VBox crearTarjeta(String titulo, String valor, String extra) {
        // ... (este método no cambia)
        VBox tarjeta = new VBox(5);
        tarjeta.setPrefWidth(250);
        tarjeta.setPadding(new Insets(15));
        tarjeta.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 8;");
        Label lblTitulo = new Label(titulo);
        lblTitulo.setStyle("-fx-font-weight: bold;");
        Label lblValor = new Label(valor);
        lblValor.setFont(new Font(20));
        tarjeta.getChildren().addAll(lblTitulo, lblValor);
        if (!extra.isEmpty()) {
            Label lblExtra = new Label(extra);
            if (extra.contains("Verde")) lblExtra.setStyle("-fx-text-fill: #27ae60;");
            else if (extra.contains("Rojo")) lblExtra.setStyle("-fx-text-fill: #c0392b;");
            tarjeta.getChildren().add(lblExtra);
        }
        return tarjeta;
    }

    public HBox getView() {
        return view;
    }
}