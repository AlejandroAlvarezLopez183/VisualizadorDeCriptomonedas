package tradingia.UI.componentes;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import tradingia.UI.Estilos;

import java.util.List;

public class GraficoDistribucionPortafolio {
    private final VBox view;

    public GraficoDistribucionPortafolio(List<TablaActivosPortafolio.ActivoAgregado> activos) {
        view = new VBox(12);
        view.setPadding(new Insets(18));
        view.setStyle(Estilos.STYLE_SURFACE);

        Label titulo = new Label("🥧  Distribución de Activos por Valor");
        titulo.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
            "-fx-font-size: 15px; " +
            "-fx-font-weight: bold;"
        );

        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        double valorTotal = 0;
        for (TablaActivosPortafolio.ActivoAgregado activo : activos) {
            valorTotal += activo.getValorActualMXN();
        }

        if (valorTotal > 0) {
            for (TablaActivosPortafolio.ActivoAgregado activo : activos) {
                double porcentaje = (activo.getValorActualMXN() / valorTotal) * 100;
                pieChartData.add(new PieChart.Data(
                    String.format("%s (%.1f%%)", activo.getNombre(), porcentaje),
                    activo.getValorActualMXN()
                ));
            }
        }

        if (pieChartData.isEmpty()) {
            Label vacio = new Label("Añade activos a tu portafolio para ver su distribución.");
            vacio.setStyle(Estilos.STYLE_TEXT_SECONDARY + " -fx-font-size: 13px;");
            view.getChildren().addAll(titulo, vacio);
        } else {
            PieChart chart = new PieChart(pieChartData);
            chart.setStyle("-fx-background-color: transparent;");
            view.getChildren().addAll(titulo, chart);
        }
    }

    public VBox getView() {
        return view;
    }
}