package tradingia.UI.componentes;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

public class VistaHome {
    private final ScrollPane view;

    public VistaHome() {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(20);
        grid.setVgap(20);

        PanelMetricas panelMetricas = new PanelMetricas();
        PanelWatchlist panelWatchlist = new PanelWatchlist();
        PanelPortafolio panelPortafolio = new PanelPortafolio();
        PanelMovers panelMovers = new PanelMovers();

        grid.add(panelMetricas.getView(), 0, 0, 2, 1);
        grid.add(panelWatchlist.getView(), 0, 1);
        grid.add(panelPortafolio.getView(), 1, 1);
        grid.add(panelMovers.getView(), 1, 2);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(65);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(35);
        grid.getColumnConstraints().addAll(col1, col2);
        
        GridPane.setVgrow(panelWatchlist.getView(), Priority.ALWAYS);

        view = new ScrollPane(grid);
        view.setFitToWidth(true);
        view.setStyle("-fx-background-color: transparent;");
    }

    public Node getView() {
        return view;
    }
}