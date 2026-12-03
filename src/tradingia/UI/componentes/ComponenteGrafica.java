package tradingia.UI.componentes;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;
import tradingia.UI.Estilos;
import tradingia.api.AppContext;
import tradingia.api.BinanceService;
import tradingia.api.PredictionService;
import tradingia.modelo.Candlestick;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

public class ComponenteGrafica {
    private final VBox view;
    private final AppContext appContext;
    private final BinanceService binanceService;
    private final PredictionService predictionService;
    private final XYChart.Series<String, Number> series;
    private final String symbol;
    private final String userSelection;
    private Timeline timeline;
    private final LineChart<String, Number> lineChart;
    private final Canvas candleCanvas;
    private final AnchorPane chartContainer;
    private final Label tooltip;
    private static final int WARMUP_CANDLES = 50;

    private final Button btnLinea;
    private final Button btnVelas;
    private final Label lblEstadoSenal;

    private boolean modoVelas;
    private List<Candlestick> ultimasVelas = new ArrayList<>();
    private List<PredictionService.SignalInfo> ultimasSenales = new ArrayList<>();
    private String ultimoDateFormat = "HH:mm";
    private int hoverIndex = -1;

    public ComponenteGrafica(String symbol, String userSelection, AppContext appContext) {
        this(symbol, userSelection, appContext, false);
    }

    public ComponenteGrafica(String symbol, String userSelection, AppContext appContext, boolean iniciarEnVelas) {
        this.appContext = appContext;
        this.binanceService = appContext.getBinanceService();
        this.predictionService = appContext.getPredictionService();
        this.symbol = symbol;
        this.userSelection = userSelection;
        this.modoVelas = iniciarEnVelas;
        this.series = new XYChart.Series<>();

        // ── Encabezado + Señal actual + Toggle Línea / Velas ──────────────────
        Label tituloMoneda = new Label(symbol + " — Horizonte " + userSelection);
        tituloMoneda.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
            "-fx-font-size: 15px; " +
            "-fx-font-weight: bold;"
        );

        lblEstadoSenal = new Label("Analizando...");
        lblEstadoSenal.setStyle(
            "-fx-background-color: rgba(148,163,184,0.14); " +
            "-fx-text-fill: " + Estilos.TEXT_SECONDARY + "; " +
            "-fx-font-size: 11px; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 6; " +
            "-fx-padding: 3 8 3 8;"
        );

        btnLinea = new Button("📈 Línea");
        btnVelas = new Button("🕯 Velas");
        btnLinea.setOnAction(e -> cambiarModo(false));
        btnVelas.setOnAction(e -> cambiarModo(true));

        HBox toggleBox = new HBox(4, btnLinea, btnVelas);
        toggleBox.setPadding(new Insets(3));
        toggleBox.setStyle(
            "-fx-background-color: " + Estilos.BG_DARK + "; " +
            "-fx-background-radius: 8; " +
            "-fx-border-color: " + Estilos.BORDER + "; " +
            "-fx-border-radius: 8;"
        );

        Pane spacer = new Pane();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topHeader = new HBox(12, tituloMoneda, lblEstadoSenal, spacer, toggleBox);
        topHeader.setAlignment(Pos.CENTER_LEFT);

        // ── Gráfica de Línea ──────────────────────────────────────────────────
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Precio (USDT)");
        yAxis.setForceZeroInRange(false);

        lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Evolución del Precio con Señales Técnicas");
        lineChart.setLegendVisible(false);
        lineChart.setAnimated(false);
        lineChart.setCreateSymbols(true);
        lineChart.setMinWidth(0);
        lineChart.setPrefWidth(0);
        lineChart.setPrefHeight(390);
        lineChart.setMinHeight(350);
        lineChart.setStyle("-fx-background-color: transparent;");
        lineChart.getData().add(series);

        // ── Gráfica de Velas Japonesas (Canvas) ───────────────────────────────
        candleCanvas = new Canvas(0, 390);
        candleCanvas.setManaged(false);
        configurarInteraccionVelas();

        // ── Tooltip compartido ────────────────────────────────────────────────
        tooltip = new Label("");
        tooltip.setMouseTransparent(true);
        tooltip.setWrapText(true);
        tooltip.setMaxWidth(260);
        tooltip.setStyle(
            "-fx-background-color: " + Estilos.TOPBAR + "; " +
            "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
            "-fx-border-color: " + Estilos.BORDER_LIGHT + "; " +
            "-fx-border-radius: 6; " +
            "-fx-background-radius: 6; " +
            "-fx-font-size: 12px; " +
            "-fx-padding: 8 10 8 10;"
        );
        tooltip.setVisible(false);

        chartContainer = new AnchorPane(lineChart, candleCanvas, tooltip);
        chartContainer.setMinWidth(0);
        chartContainer.setPrefWidth(0);
        chartContainer.setMinHeight(390);
        chartContainer.setPrefHeight(390);

        AnchorPane.setTopAnchor(lineChart, 0.0);
        AnchorPane.setBottomAnchor(lineChart, 0.0);
        AnchorPane.setLeftAnchor(lineChart, 0.0);
        AnchorPane.setRightAnchor(lineChart, 0.0);

        chartContainer.widthProperty().addListener((obs, o, n) -> {
            candleCanvas.setWidth(Math.max(100, n.doubleValue()));
            if (modoVelas) dibujarVelas();
        });
        chartContainer.heightProperty().addListener((obs, o, n) -> {
            candleCanvas.setHeight(Math.max(100, n.doubleValue()));
            if (modoVelas) dibujarVelas();
        });

        view = new VBox(12, topHeader, chartContainer);
        view.setMinWidth(0);
        view.setPadding(new Insets(18));
        view.setStyle(Estilos.STYLE_SURFACE);

        actualizarVisibilidadModo();
        setupTimeline();
    }

    public boolean isModoVelas() {
        return modoVelas;
    }

    private void cambiarModo(boolean velas) {
        this.modoVelas = velas;
        tooltip.setVisible(false);
        actualizarVisibilidadModo();
        if (modoVelas) {
            candleCanvas.setWidth(Math.max(100, chartContainer.getWidth()));
            candleCanvas.setHeight(Math.max(350, chartContainer.getHeight()));
            dibujarVelas();
        }
    }

    private void actualizarVisibilidadModo() {
        lineChart.setVisible(!modoVelas);
        lineChart.setManaged(!modoVelas);
        candleCanvas.setVisible(modoVelas);
        btnLinea.getStyleClass().setAll(modoVelas ? "period-btn" : "period-btn-active");
        btnVelas.getStyleClass().setAll(modoVelas ? "period-btn-active" : "period-btn");
    }

    private void configurarInteraccionVelas() {
        candleCanvas.setOnMouseMoved(e -> {
            if (!modoVelas || ultimasVelas.isEmpty()) return;
            double padLeft = 16;
            double padRight = 88;
            double plotW = candleCanvas.getWidth() - padLeft - padRight;
            if (plotW <= 0) return;

            double relX = e.getX() - padLeft;
            int idx = (int) Math.floor((relX / plotW) * ultimasVelas.size());
            if (idx >= 0 && idx < ultimasVelas.size()) {
                hoverIndex = idx;
                dibujarVelas();
                Candlestick c = ultimasVelas.get(idx);
                SimpleDateFormat sdf = new SimpleDateFormat(ultimoDateFormat);
                sdf.setTimeZone(TimeZone.getDefault());
                PredictionService.SignalInfo info = obtenerInfo(idx);
                String lineaSenal = formatearLineaSenal(info);
                tooltip.setText(String.format(Locale.US,
                    "%s\nO: $%.2f  H: $%.2f\nL: $%.2f  C: $%.2f\n%s",
                    sdf.format(new Date(c.getOpenTime())),
                    c.getOpen(), c.getHigh(), c.getLow(), c.getClose(), lineaSenal
                ));
                double tipW = 265;
                double tx = (e.getX() + 16 + tipW > candleCanvas.getWidth())
                    ? Math.max(10, e.getX() - tipW - 14)
                    : e.getX() + 16;
                double ty = Math.max(10, Math.min(e.getY() - 50, candleCanvas.getHeight() - 110));
                tooltip.setLayoutX(tx);
                tooltip.setLayoutY(ty);
                tooltip.setVisible(true);
            } else {
                hoverIndex = -1;
                tooltip.setVisible(false);
                dibujarVelas();
            }
        });

        candleCanvas.setOnMouseExited(e -> {
            hoverIndex = -1;
            tooltip.setVisible(false);
            if (modoVelas) dibujarVelas();
        });
    }

    private void dibujarVelas() {
        double w = candleCanvas.getWidth();
        double h = candleCanvas.getHeight();
        if (w <= 20 || h <= 20) return;

        GraphicsContext gc = candleCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, w, h);

        // Fondo del plot
        gc.setFill(Color.web("#0d131f"));
        gc.fillRoundRect(0, 0, w, h, 10, 10);
        gc.setStroke(Color.web("#1e293b"));
        gc.setLineWidth(1);
        gc.strokeRoundRect(0.5, 0.5, w - 1, h - 1, 10, 10);

        if (ultimasVelas.isEmpty()) {
            gc.setFill(Color.web("#94a3b8"));
            gc.setFont(Font.font("Segoe UI", 13));
            gc.fillText("Cargando velas desde Binance...", 20, h / 2);
            return;
        }

        double padLeft = 16;
        double padRight = 88;
        double padTop = 22;
        double padBottom = 30;
        double plotW = w - padLeft - padRight;
        double plotH = h - padTop - padBottom;

        double minLow = Double.MAX_VALUE;
        double maxHigh = Double.MIN_VALUE;
        for (Candlestick c : ultimasVelas) {
            if (c.getLow() < minLow) minLow = c.getLow();
            if (c.getHigh() > maxHigh) maxHigh = c.getHigh();
        }
        double range = maxHigh - minLow;
        if (range <= 0) range = Math.max(1.0, maxHigh * 0.01);
        minLow -= range * 0.06;
        maxHigh += range * 0.06;
        range = maxHigh - minLow;

        // Cuadrícula horizontal + etiquetas de precio a la derecha
        int gridLines = 5;
        gc.setFont(Font.font("Segoe UI", 11));
        for (int g = 0; g <= gridLines; g++) {
            double y = padTop + (plotH * g / gridLines);
            double priceVal = maxHigh - (range * g / gridLines);
            gc.setStroke(Color.rgb(148, 163, 184, 0.12));
            gc.setLineWidth(1);
            gc.strokeLine(padLeft, y, padLeft + plotW, y);

            gc.setFill(Color.web("#94a3b8"));
            String label = priceVal >= 1.0
                ? String.format(Locale.US, "$%,.2f", priceVal)
                : String.format(Locale.US, "$%.4f", priceVal);
            gc.fillText(label, padLeft + plotW + 6, y + 4);
        }

        int n = ultimasVelas.size();
        double step = plotW / n;
        double candleW = Math.max(3, Math.min(14, step * 0.65));

        SimpleDateFormat sdf = new SimpleDateFormat(ultimoDateFormat);
        sdf.setTimeZone(TimeZone.getDefault());
        int labelEvery = Math.max(1, n / 6);

        for (int i = 0; i < n; i++) {
            Candlestick c = ultimasVelas.get(i);
            double centerX = padLeft + (i + 0.5) * step;

            double yHigh  = padTop + ((maxHigh - c.getHigh())  / range) * plotH;
            double yLow   = padTop + ((maxHigh - c.getLow())   / range) * plotH;
            double yOpen  = padTop + ((maxHigh - c.getOpen())  / range) * plotH;
            double yClose = padTop + ((maxHigh - c.getClose()) / range) * plotH;

            boolean alcista = c.getClose() >= c.getOpen();
            Color colorVela = alcista ? Color.web(Estilos.GREEN) : Color.web(Estilos.RED);

            // Línea vertical de hover
            if (i == hoverIndex) {
                gc.setStroke(Color.rgb(241, 245, 249, 0.25));
                gc.setLineWidth(1);
                gc.strokeLine(centerX, padTop, centerX, padTop + plotH);
            }

            // Mecha
            gc.setStroke(colorVela);
            gc.setLineWidth(1.4);
            gc.strokeLine(centerX, yHigh, centerX, yLow);

            // Cuerpo
            double bodyTop = Math.min(yOpen, yClose);
            double bodyH = Math.max(2.0, Math.abs(yClose - yOpen));
            gc.setFill(colorVela);
            gc.fillRect(centerX - candleW / 2, bodyTop, candleW, bodyH);

            // Señal técnica (triángulo sutil)
            PredictionService.Signal sig = obtenerInfo(i).getSignal();
            if (sig == PredictionService.Signal.BUY) {
                gc.setFill(Color.web(Estilos.GREEN));
                double ty = Math.min(padTop + plotH - 2, yLow + 12);
                gc.fillPolygon(
                    new double[]{centerX, centerX - 4, centerX + 4},
                    new double[]{ty - 6, ty, ty},
                    3
                );
            } else if (sig == PredictionService.Signal.SELL) {
                gc.setFill(Color.web(Estilos.RED));
                double ty = Math.max(padTop + 8, yHigh - 12);
                gc.fillPolygon(
                    new double[]{centerX, centerX - 4, centerX + 4},
                    new double[]{ty + 6, ty, ty},
                    3
                );
            }

            // Etiquetas de tiempo en eje X
            if (i % labelEvery == 0) {
                gc.setFill(Color.web("#64748b"));
                gc.fillText(sdf.format(new Date(c.getOpenTime())), centerX - 18, h - 10);
            }
        }
    }

    private PredictionService.SignalInfo obtenerInfo(int idx) {
        if (idx >= 0 && idx < ultimasSenales.size()) {
            return ultimasSenales.get(idx);
        }
        return new PredictionService.SignalInfo(PredictionService.Signal.HOLD, 0, "Sin confluencia");
    }

    private String formatearLineaSenal(PredictionService.SignalInfo info) {
        return switch (info.getSignal()) {
            case BUY -> "Señal: COMPRA (" + info.getConfidence() + "%)\n" + info.getReason();
            case SELL -> "Señal: VENTA (" + info.getConfidence() + "%)\n" + info.getReason();
            case HOLD -> "Señal: MANTENER";
        };
    }

    private void actualizarPillUltimaSenal(List<PredictionService.SignalInfo> infos) {
        if (infos == null || infos.isEmpty()) return;
        PredictionService.SignalInfo ultima = infos.get(infos.size() - 1);
        switch (ultima.getSignal()) {
            case BUY:
                lblEstadoSenal.setText("▲ COMPRA (" + ultima.getConfidence() + "%)");
                lblEstadoSenal.setStyle(Estilos.styleBadge(true));
                break;
            case SELL:
                lblEstadoSenal.setText("▼ VENTA (" + ultima.getConfidence() + "%)");
                lblEstadoSenal.setStyle(Estilos.styleBadge(false));
                break;
            case HOLD:
            default:
                lblEstadoSenal.setText("● MANTENER");
                lblEstadoSenal.setStyle(
                    "-fx-background-color: rgba(148,163,184,0.14); " +
                    "-fx-text-fill: " + Estilos.TEXT_SECONDARY + "; " +
                    "-fx-font-size: 12px; " +
                    "-fx-font-weight: bold; " +
                    "-fx-background-radius: 6; " +
                    "-fx-padding: 3 8 3 8;"
                );
                break;
        }
    }

    private void addTooltipToDataPoints() {
        for (int i = 0; i < series.getData().size(); i++) {
            XYChart.Data<String, Number> data = series.getData().get(i);
            Node node = data.getNode();
            if (node == null) continue;
            PredictionService.SignalInfo info = obtenerInfo(i);
            String lineaSenal = formatearLineaSenal(info);
            node.setOnMouseEntered(event -> {
                Point2D containerCoords = chartContainer.localToScene(0, 0);
                double relX = event.getSceneX() - containerCoords.getX();
                double relY = event.getSceneY() - containerCoords.getY();
                double tipW = 265;
                double tooltipX = (relX + 14 + tipW > chartContainer.getWidth())
                    ? Math.max(8, relX - tipW - 14)
                    : Math.max(8, relX + 14);
                double tooltipY = Math.max(8, Math.min(relY - 60, chartContainer.getHeight() - 105));
                tooltip.setLayoutX(tooltipX);
                tooltip.setLayoutY(tooltipY);
                tooltip.setText(String.format(Locale.US, "Precio: $%.2f\nFecha: %s\n%s",
                    data.getYValue().doubleValue(), data.getXValue(), lineaSenal));
                tooltip.setVisible(true);
            });
            node.setOnMouseExited(event -> tooltip.setVisible(false));
        }
    }

    private void setupTimeline() {
        if ("1H".equals(userSelection)) {
            timeline = new Timeline(new KeyFrame(Duration.seconds(10), event -> updateChartData()));
            timeline.setCycleCount(Timeline.INDEFINITE);
            timeline.play();
        }
        updateChartData();
    }

    private void updateChartData() {
        String apiInterval;
        int limit;
        String dateFormat;
        switch (userSelection) {
            case "1H": apiInterval = "1m"; limit = 60; dateFormat = "HH:mm"; break;
            case "1D": apiInterval = "1h"; limit = 24; dateFormat = "dd/MM HH:00"; break;
            case "1S": apiInterval = "4h"; limit = 42; dateFormat = "dd/MM HH:00"; break;
            case "1M": apiInterval = "1d"; limit = 30; dateFormat = "yyyy-MM-dd"; break;
            case "3M": apiInterval = "1d"; limit = 90; dateFormat = "yyyy-MM-dd"; break;
            case "1A": apiInterval = "1w"; limit = 52; dateFormat = "yyyy-MM-dd"; break;
            default:   apiInterval = "1h"; limit = 24; dateFormat = "HH:00"; break;
        }
        final String finalApiInterval = apiInterval;
        final int finalLimit = limit;
        final String finalDateFormat = dateFormat;
        final SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
        sdf.setTimeZone(TimeZone.getDefault());

        appContext.getExecutor().submit(() -> {
            // Pedimos velas extra de calentamiento para que EMA 21, MACD 26 y Bollinger 20 sean exactos
            List<Candlestick> klinesCompletas = binanceService.getKlines(symbol, finalApiInterval, finalLimit + WARMUP_CANDLES);
            if (klinesCompletas.isEmpty()) return;

            int visibleCount = Math.min(finalLimit, klinesCompletas.size());
            List<PredictionService.SignalInfo> senalesVisibles = predictionService.analyze(klinesCompletas, visibleCount);
            List<Candlestick> velasVisibles = new ArrayList<>(
                klinesCompletas.subList(klinesCompletas.size() - visibleCount, klinesCompletas.size())
            );

            Platform.runLater(() -> {
                this.ultimasVelas = velasVisibles;
                this.ultimasSenales = senalesVisibles;
                this.ultimoDateFormat = finalDateFormat;
                actualizarPillUltimaSenal(senalesVisibles);

                series.getData().clear();
                for (Candlestick candle : velasVisibles) {
                    String formattedTime = sdf.format(new Date(candle.getOpenTime()));
                    series.getData().add(new XYChart.Data<>(formattedTime, candle.getClose()));
                }

                if (modoVelas) {
                    candleCanvas.setWidth(Math.max(100, chartContainer.getWidth()));
                    candleCanvas.setHeight(Math.max(350, chartContainer.getHeight()));
                    dibujarVelas();
                }

                Platform.runLater(() -> {
                    for (int i = 0; i < series.getData().size(); i++) {
                        Node node = series.getData().get(i).getNode();
                        if (node != null) {
                            PredictionService.Signal signal = obtenerInfo(i).getSignal();
                            switch (signal) {
                                case BUY:
                                    node.setStyle("-fx-background-color: " + Estilos.GREEN + ", " + Estilos.BG_DARK + "; -fx-background-insets: 0, 2; -fx-padding: 5px;");
                                    break;
                                case SELL:
                                    node.setStyle("-fx-background-color: " + Estilos.RED + ", " + Estilos.BG_DARK + "; -fx-background-insets: 0, 2; -fx-padding: 5px;");
                                    break;
                                case HOLD:
                                default:
                                    node.setStyle("-fx-background-color: " + Estilos.TEXT_SECONDARY + ", " + Estilos.BG_DARK + "; -fx-background-insets: 0, 2; -fx-padding: 3px;");
                                    break;
                            }
                        }
                    }
                    addTooltipToDataPoints();
                });
            });
        });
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