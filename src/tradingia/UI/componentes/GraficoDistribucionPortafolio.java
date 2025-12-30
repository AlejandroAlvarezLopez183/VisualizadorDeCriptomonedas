package tradingia.UI.componentes;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.util.List;

public class GraficoDistribucionPortafolio {
    private final VBox view;

    public GraficoDistribucionPortafolio(List<TablaActivosPortafolio.ActivoAgregado> activos) {
        view = new VBox(10);
        view.setPadding(new Insets(10));
        view.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 8;");

        Label titulo = new Label("Distribución de Activos por Valor");
        titulo.setFont(new Font("Arial Bold", 18));

        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        double valorTotal = 0;
        for (TablaActivosPortafolio.ActivoAgregado activo : activos) {
            valorTotal += activo.getValorActualMXN();
        }

        if (valorTotal > 0) {
            for (TablaActivosPortafolio.ActivoAgregado activo : activos) {
                double porcentaje = (activo.getValorActualMXN() / valorTotal) * 100;
                pieChartData.add(new PieChart.Data(String.format("%s (%.1f%%)", activo.getNombre(), porcentaje), activo.getValorActualMXN()));
            }
        }

        PieChart chart = new PieChart(pieChartData);

        view.getChildren().addAll(titulo, chart);
    }

    public VBox getView() {
        return view;
    }
}