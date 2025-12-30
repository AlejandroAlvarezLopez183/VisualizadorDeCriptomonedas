package tradingia.modelo;

public class Transaccion {
    private int id;
    private String nombreActivo;
    private String apiSymbol;
    private double cantidad;
    private double precioCompraUSD; // Guardaremos el precio base en USD
    private long fechaCompra; // Usaremos timestamp para la fecha

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombreActivo() { return nombreActivo; }
    public void setNombreActivo(String nombreActivo) { this.nombreActivo = nombreActivo; }
    public String getApiSymbol() { return apiSymbol; }
    public void setApiSymbol(String apiSymbol) { this.apiSymbol = apiSymbol; }
    public double getCantidad() { return cantidad; }
    public void setCantidad(double cantidad) { this.cantidad = cantidad; }
    public double getPrecioCompraUSD() { return precioCompraUSD; }
    public void setPrecioCompraUSD(double precioCompraUSD) { this.precioCompraUSD = precioCompraUSD; }
    public long getFechaCompra() { return fechaCompra; }
    public void setFechaCompra(long fechaCompra) { this.fechaCompra = fechaCompra; }
}