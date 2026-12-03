package tradingia.UI.componentes;

import javafx.collections.FXCollections;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import tradingia.UI.Estilos;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class TablaActivosPortafolio {

    private final TableView<ActivoAgregado> view;

    public TablaActivosPortafolio(List<ActivoAgregado> activosCalculados) {
        view = new TableView<>();
        view.setStyle(
            "-fx-background-color: " + Estilos.BG_SURFACE + "; " +
            "-fx-border-color: " + Estilos.BORDER + "; " +
            "-fx-border-radius: 10; " +
            "-fx-background-radius: 10; " +
            "-fx-table-cell-border-color: " + Estilos.BORDER + ";"
        );
        view.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        view.setFixedCellSize(38);

        Label placeholder = new Label("No tienes activos registrados en tu portafolio.");
        placeholder.setStyle(Estilos.STYLE_TEXT_SECONDARY + " -fx-font-size: 13px;");
        view.setPlaceholder(placeholder);

        TableColumn<ActivoAgregado, String> colActivo = new TableColumn<>("Activo");
        colActivo.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        estilizarColumna(colActivo, false);

        TableColumn<ActivoAgregado, Double> colCantidad = new TableColumn<>("Cantidad");
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        estilizarColumna(colCantidad, true);

        TableColumn<ActivoAgregado, String> colFechaCompra = new TableColumn<>("Fecha Compra (Prom.)");
        colFechaCompra.setCellValueFactory(new PropertyValueFactory<>("fechaPromedioCompra"));
        estilizarColumna(colFechaCompra, false);

        TableColumn<ActivoAgregado, String> colPrecioCompra = new TableColumn<>("Precio Compra (MXN)");
        colPrecioCompra.setCellValueFactory(new PropertyValueFactory<>("precioCompraMXN"));
        estilizarColumna(colPrecioCompra, true);

        TableColumn<ActivoAgregado, String> colPL = new TableColumn<>("Ganancia/Pérdida (MXN)");
        colPL.setCellValueFactory(new PropertyValueFactory<>("gananciaPerdidaMXN"));
        estilizarColumnaPL(colPL);

        TableColumn<ActivoAgregado, String> colPLPorcentaje = new TableColumn<>("P/L (%)");
        colPLPorcentaje.setCellValueFactory(new PropertyValueFactory<>("gananciaPerdidaPorcentaje"));
        estilizarColumnaPL(colPLPorcentaje);

        view.getColumns().addAll(colActivo, colCantidad, colFechaCompra, colPrecioCompra, colPL, colPLPorcentaje);
        view.setItems(FXCollections.observableArrayList(activosCalculados));
        view.setPrefHeight(250);
    }

    private <T> void estilizarColumna(TableColumn<ActivoAgregado, T> col, boolean alignRight) {
        col.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    setStyle(
                        "-fx-text-fill: " + Estilos.TEXT_PRIMARY + "; " +
                        "-fx-background-color: transparent;" +
                        (alignRight ? " -fx-alignment: CENTER_RIGHT;" : "")
                    );
                }
            }
        });
    }

    private void estilizarColumnaPL(TableColumn<ActivoAgregado, String> col) {
        col.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    boolean negativo = item.contains("-");
                    String color = "N/A".equals(item)
                        ? Estilos.STYLE_TEXT_SECONDARY
                        : (negativo ? Estilos.STYLE_TEXT_RED : Estilos.STYLE_TEXT_GREEN);
                    setStyle(color + " -fx-alignment: CENTER_RIGHT; -fx-background-color: transparent;");
                }
            }
        });
    }

    public TableView<ActivoAgregado> getView() {
        return view;
    }

    // --- CLASE INTERNA MODIFICADA ---
    public static class ActivoAgregado {
        private final String nombre;
        private double cantidad;
        private double costoTotalUSD;
        private double fechaPonderada;
        // Nuevas propiedades para los cálculos
        private double valorActualMXN = 0;
        private double gananciaPerdidaNumericaMXN = 0;

        private String fechaPromedioCompra = "N/A";
        private String precioCompraMXN = "N/A";
        private String gananciaPerdidaMXN = "N/A";
        private String gananciaPerdidaPorcentaje = "N/A";

        public ActivoAgregado(String nombre) { this.nombre = nombre; }

        public void agregarTransaccion(double cant, double precioUSD, long fechaCompra) {
            this.costoTotalUSD += cant * precioUSD;
            this.cantidad += cant;
            this.fechaPonderada += fechaCompra * cant;
        }

        public void calcularSinPL(double tasaUsdMxn) {
            double precioPromedioCompraUSD = (cantidad > 0) ? costoTotalUSD / cantidad : 0;
            this.precioCompraMXN = String.format("$%.2f", precioPromedioCompraUSD * tasaUsdMxn);
            if (cantidad > 0) {
                long fechaPromedioMillis = Math.round(fechaPonderada / cantidad);
                this.fechaPromedioCompra = new SimpleDateFormat("yyyy-MM-dd").format(new Date(fechaPromedioMillis));
            }
        }

        public void calcularPL(double precioActualUSD, double tasaUsdMxn) {
            calcularSinPL(tasaUsdMxn); // Reutilizamos el cálculo base

            double valorActualUSD = cantidad * precioActualUSD;
            double pl_usd = valorActualUSD - costoTotalUSD;

            this.valorActualMXN = valorActualUSD * tasaUsdMxn;
            this.gananciaPerdidaNumericaMXN = pl_usd * tasaUsdMxn;
            this.gananciaPerdidaMXN = String.format("$%+.2f", this.gananciaPerdidaNumericaMXN);

            double costoTotalMXN = costoTotalUSD * tasaUsdMxn;
            double pl_porcentaje = (costoTotalMXN > 0) ? (this.gananciaPerdidaNumericaMXN / costoTotalMXN) * 100 : 0;
            this.gananciaPerdidaPorcentaje = String.format("%+.2f%%", pl_porcentaje);
        }

        // Getters para PropertyValueFactory
        public String getNombre() { return nombre; }
        public double getCantidad() { return cantidad; }
        public String getFechaPromedioCompra() { return fechaPromedioCompra; }
        public String getPrecioCompraMXN() { return precioCompraMXN; }
        public String getGananciaPerdidaMXN() { return gananciaPerdidaMXN; }
        public String getGananciaPerdidaPorcentaje() { return gananciaPerdidaPorcentaje; }
        // Getters para los cálculos
        public double getValorActualMXN() { return valorActualMXN; }
        public double getGananciaPerdidaNumericaMXN() { return gananciaPerdidaNumericaMXN; }
    }
}