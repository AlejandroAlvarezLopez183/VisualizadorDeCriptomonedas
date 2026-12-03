package tradingia.UI.componentes;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import tradingia.UI.Estilos;
import tradingia.UI.MenuPrincipal;
import tradingia.api.AppContext;
import tradingia.api.BinanceService;
import tradingia.api.DatabaseService;
import tradingia.modelo.Moneda;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class VistaListaMonedas {
    private final ScrollPane view;
    private final MenuPrincipal menuPrincipal;
    private final AppContext appContext;
    private final DatabaseService databaseService;
    private final BinanceService binanceService;
    private final VBox content;
    private final VBox listaContenedor;
    private final TextField buscador;
    private final List<Moneda> todasLasMonedas = new ArrayList<>();
    private final Map<String, BinanceService.Ticker24h> tickersMap = new HashMap<>();

    public VistaListaMonedas(MenuPrincipal menuPrincipal, AppContext appContext) {
        this.menuPrincipal = menuPrincipal;
        this.appContext = appContext;
        this.databaseService = appContext.getDatabaseService();
        this.binanceService = appContext.getBinanceService();

        content = new VBox(16);
        content.setPadding(new Insets(24));
        content.setStyle("-fx-background-color: " + Estilos.BG_DARK + ";");

        // ── Encabezado + Buscador + Botón Añadir ──────────────────────────────
        Label lblTitulo = new Label("🪙  Mercado de Criptomonedas");
        lblTitulo.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
            "-fx-font-size: 20px; " +
            "-fx-font-weight: bold;"
        );

        buscador = new TextField();
        buscador.setPromptText("🔍  Buscar por nombre o símbolo...");
        buscador.setStyle(Estilos.STYLE_INPUT);
        buscador.setPrefWidth(270);
        buscador.textProperty().addListener((obs, oldVal, newVal) -> renderizarLista(newVal));

        Button btnAnadirMoneda = new Button("＋  Añadir Moneda");
        btnAnadirMoneda.setStyle(Estilos.STYLE_BTN_PRIMARY);
        btnAnadirMoneda.setOnMouseEntered(e -> btnAnadirMoneda.setStyle(
            Estilos.STYLE_BTN_PRIMARY.replace(Estilos.ACCENT, Estilos.ACCENT_DIM)
        ));
        btnAnadirMoneda.setOnMouseExited(e -> btnAnadirMoneda.setStyle(Estilos.STYLE_BTN_PRIMARY));
        btnAnadirMoneda.setOnAction(e -> mostrarDialogoAnadirMoneda());

        Pane spacer = new Pane();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox headerBar = new HBox(12, lblTitulo, spacer, buscador, btnAnadirMoneda);
        headerBar.setAlignment(Pos.CENTER_LEFT);

        listaContenedor = new VBox(8);
        Label lblCargando = new Label("⏳  Cargando monedas y precios en vivo...");
        lblCargando.setStyle("-fx-text-fill: " + Estilos.TEXT_SECONDARY + "; -fx-font-size: 13px;");
        listaContenedor.getChildren().add(lblCargando);

        content.getChildren().addAll(headerBar, listaContenedor);
        cargarMonedasEnSegundoPlano();

        view = new ScrollPane(content);
        view.setFitToWidth(true);
        view.setStyle(Estilos.STYLE_SCROLL);
    }

    private void cargarMonedasEnSegundoPlano() {
        appContext.getExecutor().submit(() -> {
            List<Moneda> monedas = databaseService.cargarMonedas();
            List<String> symbols = monedas.stream()
                    .map(Moneda::getApiSymbol)
                    .filter(s -> s != null && !s.isBlank())
                    .collect(Collectors.toList());
            Map<String, BinanceService.Ticker24h> tickers = binanceService.getTickers24h(symbols);

            Platform.runLater(() -> {
                todasLasMonedas.clear();
                todasLasMonedas.addAll(monedas);
                tickersMap.clear();
                tickersMap.putAll(tickers);
                renderizarLista(buscador.getText());
            });
        });
    }

    private void renderizarLista(String filtro) {
        listaContenedor.getChildren().clear();
        String q = filtro == null ? "" : filtro.trim().toLowerCase();

        List<Moneda> filtradas = todasLasMonedas.stream()
            .filter(m -> q.isEmpty()
                || m.getNombre().toLowerCase().contains(q)
                || (m.getApiSymbol() != null && m.getApiSymbol().toLowerCase().contains(q)))
            .collect(Collectors.toList());

        if (filtradas.isEmpty()) {
            Label vacio = new Label("No se encontraron monedas que coincidan con tu búsqueda.");
            vacio.setStyle("-fx-text-fill: " + Estilos.TEXT_SECONDARY + "; -fx-padding: 12 0 0 0;");
            listaContenedor.getChildren().add(vacio);
        } else {
            for (Moneda m : filtradas) {
                listaContenedor.getChildren().add(crearFila(m));
            }
        }
    }

    private HBox crearFila(Moneda moneda) {
        String nombre = moneda.getNombre();
        String apiSymbol = moneda.getApiSymbol();

        // ── Estrella de favorito ──────────────────────────────────────────────
        Button btnFav = new Button(moneda.isFavorita() ? "★" : "☆");
        aplicarEstiloEstrella(btnFav, moneda.isFavorita());
        btnFav.setCursor(Cursor.HAND);
        btnFav.setOnMouseClicked(e -> e.consume());
        btnFav.setOnAction(e -> {
            e.consume();
            boolean nuevoEstado = !moneda.isFavorita();
            moneda.setFavorita(nuevoEstado);
            btnFav.setText(nuevoEstado ? "★" : "☆");
            aplicarEstiloEstrella(btnFav, nuevoEstado);
            appContext.getExecutor().submit(() -> databaseService.actualizarFavorita(apiSymbol, nuevoEstado));
        });

        Label lblNombre = new Label(nombre);
        lblNombre.setStyle(
            "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
            "-fx-font-size: 15px; " +
            "-fx-font-weight: bold;"
        );

        Label lblSymbol = new Label(apiSymbol != null ? apiSymbol.replace("USDT", "") + " / USDT" : "");
        lblSymbol.setStyle(
            "-fx-text-fill: " + Estilos.ACCENT + "; " +
            "-fx-font-size: 11px; " +
            "-fx-font-weight: bold; " +
            "-fx-padding: 3 8 3 8; " +
            "-fx-background-color: rgba(0,212,170,0.10); " +
            "-fx-background-radius: 6;"
        );

        Pane spacer = new Pane();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // ── Precio + Cambio 24h en vivo ───────────────────────────────────────
        BinanceService.Ticker24h ticker = tickersMap.get(apiSymbol);
        Label lblPrecio = new Label();
        Label lblCambio = new Label();
        if (ticker != null) {
            lblPrecio.setText(formatearPrecio(ticker.getLastPrice()));
            lblPrecio.setStyle(
                "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
                "-fx-font-size: 14px; " +
                "-fx-font-weight: bold;"
            );
            lblCambio.setText(String.format(Locale.US, "%+.2f%%", ticker.getPriceChangePercent()));
            lblCambio.setStyle(Estilos.styleBadge(ticker.getPriceChangePercent() >= 0));
        } else {
            lblPrecio.setText("—");
            lblPrecio.setStyle("-fx-text-fill: " + Estilos.TEXT_MUTED + "; -fx-font-size: 13px;");
            lblCambio.setVisible(false);
            lblCambio.setManaged(false);
        }

        Label lblVer = new Label("→");
        lblVer.setStyle("-fx-text-fill: " + Estilos.TEXT_SECONDARY + "; -fx-font-size: 15px;");

        HBox fila = new HBox(12, btnFav, lblNombre, lblSymbol, spacer, lblPrecio, lblCambio, lblVer);
        fila.setPadding(new Insets(12, 18, 12, 14));
        fila.setAlignment(Pos.CENTER_LEFT);
        fila.setStyle(Estilos.STYLE_SURFACE);

        fila.setOnMouseEntered(e -> {
            fila.setStyle(Estilos.STYLE_CARD);
            lblVer.setStyle("-fx-text-fill: " + Estilos.ACCENT + "; -fx-font-size: 15px; -fx-font-weight: bold;");
        });
        fila.setOnMouseExited(e -> {
            fila.setStyle(Estilos.STYLE_SURFACE);
            lblVer.setStyle("-fx-text-fill: " + Estilos.TEXT_SECONDARY + "; -fx-font-size: 15px;");
        });

        fila.setOnMouseClicked(e -> {
            if (apiSymbol == null || apiSymbol.trim().isEmpty()) {
                return;
            }
            menuPrincipal.mostrarVistaDetalle(nombre, apiSymbol);
        });
        fila.setCursor(Cursor.HAND);
        return fila;
    }

    private void aplicarEstiloEstrella(Button btn, boolean favorita) {
        String color = favorita ? "#f59e0b" : Estilos.TEXT_MUTED;
        btn.setStyle(
            "-fx-background-color: transparent; " +
            "-fx-text-fill: " + color + "; " +
            "-fx-font-size: 17px; " +
            "-fx-padding: 2 6 2 6;"
        );
    }

    private String formatearPrecio(double precio) {
        if (precio >= 1.0) return String.format(Locale.US, "$%,.2f", precio);
        if (precio >= 0.01) return String.format(Locale.US, "$%.4f", precio);
        return String.format(Locale.US, "$%.8f", precio);
    }

    private void mostrarDialogoAnadirMoneda() {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("Añadir Criptomoneda");
        dialog.getDialogPane().setHeaderText("Nueva moneda desde Binance Spot");
        Estilos.aplicarTema(dialog.getDialogPane());

        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Ej: Toncoin");
        txtNombre.setStyle(Estilos.STYLE_INPUT);

        TextField txtSymbol = new TextField();
        txtSymbol.setPromptText("Ej: TONUSDT");
        txtSymbol.setStyle(Estilos.STYLE_INPUT);

        Label lblError = new Label();
        lblError.setStyle(Estilos.STYLE_TEXT_RED + " -fx-font-size: 12px;");
        lblError.setVisible(false);
        lblError.setManaged(false);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(16));

        Label l1 = new Label("Nombre:");
        l1.setStyle(Estilos.STYLE_TEXT_SECONDARY);
        Label l2 = new Label("Par Binance:");
        l2.setStyle(Estilos.STYLE_TEXT_SECONDARY);

        grid.add(l1, 0, 0);
        grid.add(txtNombre, 1, 0);
        grid.add(l2, 0, 1);
        grid.add(txtSymbol, 1, 1);
        grid.add(lblError, 0, 2, 2, 1);

        dialog.getDialogPane().setContent(grid);

        ButtonType btnAgregar = new ButtonType("Añadir", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().setAll(btnAgregar, ButtonType.CANCEL);

        Button okBtn = (Button) dialog.getDialogPane().lookupButton(btnAgregar);
        okBtn.setStyle(Estilos.STYLE_BTN_PRIMARY);
        okBtn.addEventFilter(ActionEvent.ACTION, event -> {
            String nombre = txtNombre.getText().trim();
            String symbol = txtSymbol.getText().trim().toUpperCase();
            if (nombre.isEmpty() || symbol.isEmpty()) {
                lblError.setText("⚠ Completa el nombre y el símbolo (ej. TONUSDT).");
                lblError.setVisible(true);
                lblError.setManaged(true);
                dialog.getDialogPane().getScene().getWindow().sizeToScene();
                event.consume();
            }
        });

        dialog.setResultConverter(btn -> btn == btnAgregar);
        dialog.showAndWait().ifPresent(ok -> {
            if (Boolean.TRUE.equals(ok)) {
                String nombre = txtNombre.getText().trim();
                String symbol = txtSymbol.getText().trim().toUpperCase();
                if (!symbol.endsWith("USDT")) {
                    symbol = symbol + "USDT";
                }
                final String finalSymbol = symbol;
                appContext.getExecutor().submit(() -> {
                    databaseService.agregarMoneda(nombre, finalSymbol);
                    cargarMonedasEnSegundoPlano();
                });
            }
        });
    }

    public Node getView() { return view; }
}