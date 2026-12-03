package tradingia.api;

import tradingia.modelo.Moneda;
import tradingia.modelo.Transaccion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseService {
    private static final String DB_URL = "jdbc:sqlite:tradingia.db";

    private static final String[][] CRIPTOS_INICIALES = {
        {"Bitcoin",    "BTCUSDT"},
        {"Ethereum",   "ETHUSDT"},
        {"BNB",        "BNBUSDT"},
        {"Solana",     "SOLUSDT"},
        {"Ripple",     "XRPUSDT"},
        {"Cardano",    "ADAUSDT"},
        {"Dogecoin",   "DOGEUSDT"},
        {"TRON",       "TRXUSDT"},
        {"Avalanche",  "AVAXUSDT"},
        {"Polkadot",   "DOTUSDT"},
        {"Chainlink",  "LINKUSDT"},
        {"Litecoin",   "LTCUSDT"},
        {"Bitcoin Cash", "BCHUSDT"},
        {"Uniswap",    "UNIUSDT"},
        {"Cosmos",     "ATOMUSDT"},
        {"Stellar",    "XLMUSDT"},
        {"NEAR Protocol", "NEARUSDT"},
        {"Sui",        "SUIUSDT"},
        {"Shiba Inu",  "SHIBUSDT"},
        {"Pepe",       "PEPEUSDT"}
    };

    public DatabaseService() {
        crearTablasSiNoExisten();
        poblarCriptosInicialesSiVacia();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    private void crearTablasSiNoExisten() {
        String sqlTransacciones = """
            CREATE TABLE IF NOT EXISTS transacciones (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre_activo TEXT NOT NULL,
                api_symbol TEXT NOT NULL,
                cantidad REAL NOT NULL,
                precio_compra_usd REAL NOT NULL,
                fecha_compra INTEGER NOT NULL
            );""";
        String sqlCriptos = """
            CREATE TABLE IF NOT EXISTS criptos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                api_symbol TEXT NOT NULL UNIQUE,
                favorita INTEGER NOT NULL DEFAULT 0
            );""";
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(sqlTransacciones);
            stmt.execute(sqlCriptos);
            migrarColumnaFavoritaSiFalta(conn);
        } catch (SQLException e) {
            System.err.println("Error al crear las tablas: " + e.getMessage());
        }
    }

    private void migrarColumnaFavoritaSiFalta(Connection conn) {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA table_info(criptos)")) {
            boolean existe = false;
            while (rs.next()) {
                if ("favorita".equalsIgnoreCase(rs.getString("name"))) {
                    existe = true;
                    break;
                }
            }
            if (!existe) {
                stmt.execute("ALTER TABLE criptos ADD COLUMN favorita INTEGER NOT NULL DEFAULT 0");
                stmt.execute("UPDATE criptos SET favorita = 1 WHERE api_symbol IN ('BTCUSDT','ETHUSDT','SOLUSDT','BNBUSDT','XRPUSDT')");
            }
        } catch (SQLException e) {
            System.err.println("Error al migrar columna favorita: " + e.getMessage());
        }
    }

    private void poblarCriptosInicialesSiVacia() {
        String countSql = "SELECT COUNT(*) FROM criptos";
        String insertSql = "INSERT OR IGNORE INTO criptos(nombre, api_symbol, favorita) VALUES(?, ?, ?)";
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(countSql)) {
            if (rs.next() && rs.getInt(1) == 0) {
                try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                    for (int i = 0; i < CRIPTOS_INICIALES.length; i++) {
                        String[] cripto = CRIPTOS_INICIALES[i];
                        pstmt.setString(1, cripto[0]);
                        pstmt.setString(2, cripto[1]);
                        pstmt.setInt(3, i < 5 ? 1 : 0);
                        pstmt.addBatch();
                    }
                    pstmt.executeBatch();
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al poblar tabla criptos: " + e.getMessage());
        }
    }

    public List<Moneda> cargarMonedas() {
        String sql = "SELECT nombre, api_symbol, favorita FROM criptos ORDER BY favorita DESC, id ASC";
        List<Moneda> monedas = new ArrayList<>();
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Moneda m = new Moneda();
                m.setNombre(rs.getString("nombre"));
                m.setApiSymbol(rs.getString("api_symbol"));
                m.setFavorita(rs.getInt("favorita") == 1);
                monedas.add(m);
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar monedas: " + e.getMessage());
        }
        return monedas;
    }

    public List<Moneda> cargarFavoritas() {
        String sql = "SELECT nombre, api_symbol, favorita FROM criptos WHERE favorita = 1 ORDER BY id ASC";
        List<Moneda> monedas = new ArrayList<>();
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Moneda m = new Moneda();
                m.setNombre(rs.getString("nombre"));
                m.setApiSymbol(rs.getString("api_symbol"));
                m.setFavorita(true);
                monedas.add(m);
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar favoritas: " + e.getMessage());
        }
        return monedas;
    }

    public boolean actualizarFavorita(String apiSymbol, boolean favorita) {
        String sql = "UPDATE criptos SET favorita = ? WHERE api_symbol = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, favorita ? 1 : 0);
            pstmt.setString(2, apiSymbol);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar favorita: " + e.getMessage());
            return false;
        }
    }

    public boolean agregarMoneda(String nombre, String apiSymbol) {
        String sql = "INSERT OR IGNORE INTO criptos(nombre, api_symbol, favorita) VALUES(?, ?, 0)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nombre.trim());
            pstmt.setString(2, apiSymbol.trim().toUpperCase());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al agregar moneda: " + e.getMessage());
            return false;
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

    public boolean actualizarTransaccion(Transaccion tx) {
        String sql = "UPDATE transacciones SET cantidad = ?, precio_compra_usd = ?, fecha_compra = ? WHERE id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, tx.getCantidad());
            pstmt.setDouble(2, tx.getPrecioCompraUSD());
            pstmt.setLong(3, tx.getFechaCompra());
            pstmt.setInt(4, tx.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar la transacción: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarTransaccion(int id) {
        String sql = "DELETE FROM transacciones WHERE id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar la transacción: " + e.getMessage());
            return false;
        }
    }
}