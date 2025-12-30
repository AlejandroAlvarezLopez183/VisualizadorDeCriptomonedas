package tradingia.api;

import tradingia.modelo.Transaccion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseService {
    private static final String DB_URL = "jdbc:sqlite:tradingia.db";

    public DatabaseService() {
        crearTablaSiNoExiste();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    private void crearTablaSiNoExiste() {
        String sql = """
            CREATE TABLE IF NOT EXISTS transacciones (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre_activo TEXT NOT NULL,
                api_symbol TEXT NOT NULL,
                cantidad REAL NOT NULL,
                precio_compra_usd REAL NOT NULL,
                fecha_compra INTEGER NOT NULL
            );""";
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Error al crear la tabla: " + e.getMessage());
        }
    }

    public void guardarTransaccion(Transaccion tx) {
        String sql = "INSERT INTO transacciones(nombre_activo, api_symbol, cantidad, precio_compra_usd, fecha_compra) VALUES(?,?,?,?,?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tx.getNombreActivo());
            pstmt.setString(2, tx.getApiSymbol());
            pstmt.setDouble(3, tx.getCantidad());
            pstmt.setDouble(4, tx.getPrecioCompraUSD());
            pstmt.setLong(5, tx.getFechaCompra());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al guardar la transacción: " + e.getMessage());
        }
    }

    public List<Transaccion> cargarTransacciones() {
        String sql = "SELECT id, nombre_activo, api_symbol, cantidad, precio_compra_usd, fecha_compra FROM transacciones";
        List<Transaccion> transacciones = new ArrayList<>();
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Transaccion tx = new Transaccion();
                tx.setId(rs.getInt("id"));
                tx.setNombreActivo(rs.getString("nombre_activo"));
                tx.setApiSymbol(rs.getString("api_symbol"));
                tx.setCantidad(rs.getDouble("cantidad"));
                tx.setPrecioCompraUSD(rs.getDouble("precio_compra_usd"));
                tx.setFechaCompra(rs.getLong("fecha_compra"));
                transacciones.add(tx);
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar las transacciones: " + e.getMessage());
        }
        return transacciones;
    }
}