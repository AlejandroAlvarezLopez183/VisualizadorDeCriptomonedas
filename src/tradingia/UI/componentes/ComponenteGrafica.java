package tradingia.UI.componentes;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.util.Duration;
import tradingia.api.BinanceService;
import tradingia.api.PredictionService; // <-- 1. AÑADE ESTOS IMPORTS
import tradingia.modelo.Candlestick;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

public class ComponenteGrafica {
    private final VBox view;
    private final BinanceService binanceService = new BinanceService();
    private final PredictionService predictionService = new PredictionService(); // <-- 2. AÑADE EL SERVICIO
    private final XYChart.Series<String, Number> series;
    private final String symbol;
    private final String userSelection;
    private Timeline timeline;
    private final LineChart<String, Number> lineChart;
    private final AnchorPane chartContainer;

    public ComponenteGrafica(String symbol, String userSelection) {
        // ... (El constructor no cambia)
        this.symbol = symbol;
        this.userSelection = userSelection;
        this.series = new XYChart.Series<>();

        Label tituloMoneda = new Label(symbol + " - Horizonte de " + userSelection);
        tituloMoneda.setFont(new Font("Arial Bold", 18));

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Precio (USDT)");
        yAxis.setForceZeroInRange(false);

        lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Evolución del Precio con Señales IA");
        lineChart.setLegendVisible(false);
        lineChart.setAnimated(false);
        lineChart.setCreateSymbols(true);
        lineChart.getData().add(series);

        chartContainer = new AnchorPane(lineChart);
        Label tooltip = new Label("");
        tooltip.setStyle("-fx-background-color: rgba(40, 40, 40, 0.8); -fx-text-fill: white; -fx-padding: 5px; -fx-background-radius: 4;");
        tooltip.setVisible(false);
        chartContainer.getChildren().add(tooltip);

        AnchorPane.setTopAnchor(lineChart, 0.0);
        AnchorPane.setBottomAnchor(lineChart, 0.0);
        AnchorPane.setLeftAnchor(lineChart, 0.0);
        AnchorPane.setRightAnchor(lineChart, 0.0);

        view = new VBox(10, tituloMoneda, chartContainer);
        view.setPadding(new Insets(10));
        view.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 5;");

        setupTimeline();
    }

    private void addTooltipToDataPoints(Label tooltip) {
        // ... (Este método no cambia)
        for (XYChart.Data<String, Number> data : series.getData()) {
            Node node = data.getNode();
            node.setOnMouseEntered(event -> {
                Point2D containerCoords = chartContainer.localToScene(0, 0);
                double tooltipX = event.getSceneX() - containerCoords.getX() - tooltip.getWidth() / 2;
                double tooltipY = event.getSceneY() - containerCoords.getY() - 40;
                tooltip.setLayoutX(tooltipX);
                tooltip.setLayoutY(tooltipY);
                tooltip.setText(String.format("Precio: %.2f\nFecha: %s", data.getYValue(), data.getXValue()));
                tooltip.setVisible(true);
            });
            node.setOnMouseExited(event -> {
                tooltip.setVisible(false);
            });
        }
    }

    private void setupTimeline() {
        // ... (Este método no cambia)
        if ("1H".equals(userSelection)) {
            timeline = new Timeline(new KeyFrame(Duration.seconds(10), event -> updateChartData()));
            timeline.setCycleCount(Timeline.INDEFINITE);
            timeline.play();
        }
        updateChartData();
    }

    private void updateChartData() {
        // ... (Configuración inicial no cambia)
        String apiInterval;
        int limit;
        String dateFormat;
        switch (userSelection) { /* ... (este switch no cambia) ... */
            case "1H": apiInterval = "1m"; limit = 60; dateFormat = "HH:mm"; break;
            case "1D": apiInterval = "1h"; limit = 24; dateFormat = "dd/MM HH:00"; break;
            case "1S": apiInterval = "4h"; limit = 42; dateFormat = "dd/MM HH:00"; break;
            case "1M": apiInterval = "1d"; limit = 30; dateFormat = "yyyy-MM-dd"; break;
            case "3M": apiInterval = "1d"; limit = 90; dateFormat = "yyyy-MM-dd"; break;
            case "1A": apiInterval = "1w"; limit = 52; dateFormat = "yyyy-MM-dd"; break;
            default: apiInterval = "1h"; limit = 24; dateFormat = "HH:00"; break;
        }
        final String finalApiInterval = apiInterval;
        final int finalLimit = limit;
        final SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
        sdf.setTimeZone(TimeZone.getDefault());

        new Thread(() -> {
            List<Candlestick> klines = binanceService.getKlines(symbol, finalApiInterval, finalLimit);
            // --- 3. LLAMAMOS AL SERVICIO DE PREDICCIÓN ---
            Map<Integer, PredictionService.Signal> signals = predictionService.getSignals(klines.size());

            if (klines.isEmpty()) return;

            Platform.runLater(() -> {
                series.getData().clear();
                for (int i = 0; i < klines.size(); i++) {
                    Candlestick candle = klines.get(i);
                    Date date = new Date(candle.getOpenTime());
                    String formattedTime = sdf.format(date);
                    XYChart.Data<String, Number> dataPoint = new XYChart.Data<>(formattedTime, candle.getClose());
                    series.getData().add(dataPoint);
                }

                // Esperamos a que los nodos se creen en la UI para poder estilizarlos
                Platform.runLater(() -> {
                    for (int i = 0; i < series.getData().size(); i++) {
                        Node node = series.getData().get(i).getNode();
                        if (node != null) {
                            PredictionService.Signal signal = signals.get(i);
                            // --- 4. APLICAMOS EL ESTILO SEGÚN LA SEÑAL ---
                            switch (signal) {
                                case BUY:
                                    node.setStyle("-fx-background-color: #27ae60, white; -fx-background-insets: 0, 2; -fx-padding: 5px;");
                                    break;
                                case SELL:
                                    node.setStyle("-fx-background-color: #c0392b, white; -fx-background-insets: 0, 2; -fx-padding: 5px;");
                                    break;
                                case HOLD:
                                default:
                                    node.setStyle("-fx-background-color: #bdc3c7, white; -fx-background-insets: 0, 2; -fx-padding: 5px;");
                                    break;
                            }
                        }
                    }
                    // Finalmente, añadimos los tooltips a los nodos ya estilizados
                    Label tooltip = (Label) chartContainer.getChildren().get(1);
                    addTooltipToDataPoints(tooltip);
                });
            });
        }).start();
    }

    public void stopTimeline() {
        if (timeline != null) {
            timeline.stop();
        }
    }

    public VBox getView() {
        return view;
    }
}