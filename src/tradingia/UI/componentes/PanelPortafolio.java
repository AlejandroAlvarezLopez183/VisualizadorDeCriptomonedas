package tradingia.UI.componentes;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

public class PanelPortafolio {
    private final VBox view;

    public PanelPortafolio() {
        view = new VBox(10);
        view.setPadding(new Insets(10));
        view.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 8;");

        Label titulo = new Label("Resumen del Portafolio");
        titulo.setFont(new Font("Arial Bold", 18));

        ObservableList<PieChart.Data> data = FXCollections.observableArrayList(
            new PieChart.Data("Bitcoin", 50), new PieChart.Data("Ethereum", 30),
            new PieChart.Data("Efectivo", 15), new PieChart.Data("Otros", 5)
        );
        
        PieChart chart = new PieChart(data);
        chart.setLegendVisible(false);

        view.getChildren().addAll(titulo, chart);
    }

    public VBox getView() {
        return view;
    }
}