package tradingia.UI.componentes;

import javafx.collections.FXCollections;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class TablaActivosPortafolio {

    private final TableView<ActivoAgregado> view;

    // EL CONSTRUCTOR AHORA RECIBE LOS DATOS YA CALCULADOS
    public TablaActivosPortafolio(List<ActivoAgregado> activosCalculados) {
        view = new TableView<>();

        // ... (las columnas no cambian)
        TableColumn<ActivoAgregado, String> colActivo = new TableColumn<>("Activo");
        colActivo.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        TableColumn<ActivoAgregado, Double> colCantidad = new TableColumn<>("Cantidad");
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        TableColumn<ActivoAgregado, String> colFechaCompra = new TableColumn<>("Fecha Compra (Prom.)");
        colFechaCompra.setCellValueFactory(new PropertyValueFactory<>("fechaPromedioCompra"));
        TableColumn<ActivoAgregado, String> colPrecioCompra = new TableColumn<>("Precio Compra (MXN)");
        colPrecioCompra.setCellValueFactory(new PropertyValueFactory<>("precioCompraMXN"));
        TableColumn<ActivoAgregado, String> colPL = new TableColumn<>("Ganancia/Pérdida (MXN)");
        colPL.setCellValueFactory(new PropertyValueFactory<>("gananciaPerdidaMXN"));
        TableColumn<ActivoAgregado, String> colPLPorcentaje = new TableColumn<>("P/L (%)");
        colPLPorcentaje.setCellValueFactory(new PropertyValueFactory<>("gananciaPerdidaPorcentaje"));

        view.getColumns().addAll(colActivo, colCantidad, colFechaCompra, colPrecioCompra, colPL, colPLPorcentaje);
        // Simplemente mostramos los datos que nos pasaron
        view.setItems(FXCollections.observableArrayList(activosCalculados));
        view.setPrefHeight(250);
    }

    public TableView<ActivoAgregado> getView() {
        return view;
    }

    // --- CLASE INTERNA MODIFICADA ---
    public static class ActivoAgregado {
        private final String nombre;
        private double cantidad;
        private double costoTotalUSD;
        private long fechaPonderada;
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
            if(cantidad > 0) this.fechaPromedioCompra = new SimpleDateFormat("yyyy-MM-dd").format(new Date(fechaPonderada / (long)cantidad));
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