package tradingia.UI.componentes;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import tradingia.UI.Estilos;

import java.util.Map;

public class PanelPortafolio {
    private final VBox view;
    private final Label titulo;
    private final PieChart chart;
    private final Label lblEstado;

    public PanelPortafolio() {
        view = new VBox(10);
        view.setPadding(new Insets(18));
        view.setStyle(Estilos.STYLE_SURFACE);

        titulo = new Label("🥧  Resumen del Portafolio");
        titulo.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
            "-fx-font-size: 15px; " +
            "-fx-font-weight: bold;"
        );

        lblEstado = new Label("⏳  Cargando distribución...");
        lblEstado.setStyle(Estilos.STYLE_TEXT_SECONDARY + " -fx-font-size: 12px;");

        chart = new PieChart();
        chart.setLegendVisible(true);
        chart.setLabelsVisible(false);
        chart.setPrefHeight(200);

        view.getChildren().addAll(titulo, lblEstado);
    }

    public void actualizarDistribucion(Map<String, Double> valoresPorActivo) {
        ObservableList<PieChart.Data> data = FXCollections.observableArrayList();
        if (valoresPorActivo != null) {
            for (Map.Entry<String, Double> entry : valoresPorActivo.entrySet()) {
                if (entry.getValue() > 0) {
                    data.add(new PieChart.Data(entry.getKey(), entry.getValue()));
                }
            }
        }

        if (data.isEmpty()) {
            lblEstado.setText("Aún no tienes activos en tu portafolio.");
            view.getChildren().setAll(titulo, lblEstado);
        } else {
            chart.setData(data);
            view.getChildren().setAll(titulo, chart);
        }
    }

    public VBox getView() {
        return view;
    }
}