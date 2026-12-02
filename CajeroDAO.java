import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Acceso a datos del módulo de cajero. Cada operación monetaria es atómica. */
public class CajeroDAO {

    public List<Cliente> buscarClientes(String criterio) throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id_cliente, codigo_cliente, dui, nombre_completo, telefono, "
                + "correo_electronico, direccion, estado FROM clientes "
                + "WHERE codigo_cliente LIKE ? OR dui LIKE ? OR nombre_completo LIKE ? "
                + "ORDER BY nombre_completo LIMIT 30";
        String filtro = "%" + criterio.trim() + "%";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, filtro);
            ps.setString(2, filtro);
            ps.setString(3, filtro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cliente c = new Cliente();
                    c.setIdCliente(rs.getInt("id_cliente"));
                    c.setCodigoCliente(rs.getString("codigo_cliente"));
                    c.setDui(rs.getString("dui"));
                    c.setNombreCompleto(rs.getString("nombre_completo"));
                    c.setTelefono(rs.getString("telefono"));
                    c.setCorreoElectronico(rs.getString("correo_electronico"));
                    c.setDireccion(rs.getString("direccion"));
                    c.setEstado(rs.getString("estado"));
                    clientes.add(c);
                }
            }
        }
        return clientes;
    }

    public Cliente buscarClientePorId(int id) throws SQLException {
        String sql = "SELECT id_cliente, codigo_cliente, dui, nombre_completo, telefono, correo_electronico, direccion, estado FROM clientes WHERE id_cliente = ?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Cliente c = new Cliente();
                c.setIdCliente(rs.getInt("id_cliente"));
                c.setCodigoCliente(rs.getString("codigo_cliente"));
                c.setDui(rs.getString("dui"));
                c.setNombreCompleto(rs.getString("nombre_completo"));
                c.setTelefono(rs.getString("telefono"));
                c.setCorreoElectronico(rs.getString("correo_electronico"));
                c.setDireccion(rs.getString("direccion"));
                c.setEstado(rs.getString("estado"));
                return c;
            }
        }
    }

    public Cuenta buscarCuenta(String numero) throws SQLException {
        String sql = "SELECT id_cuenta, numero_cuenta, id_cliente, saldo, estado FROM cuentas WHERE numero_cuenta = ?";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, numero.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return mapearCuenta(rs);
            }
        }
    }

    public List<Cuenta> listarCuentasCliente(int idCliente) throws SQLException {
        List<Cuenta> cuentas = new ArrayList<>();
        String sql = "SELECT id_cuenta, numero_cuenta, id_cliente, saldo, estado FROM cuentas WHERE id_cliente = ? ORDER BY id_cuenta";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) cuentas.add(mapearCuenta(rs));
            }
        }
        return cuentas;
    }

    public List<Movimiento> consultarMovimientos(String numeroCuenta) throws SQLException {
        List<Movimiento> movimientos = new ArrayList<>();
        String sql = "SELECT t.fecha, t.tipo, t.monto, relacionada.numero_cuenta AS cuenta_relacionada "
                + "FROM transacciones t JOIN cuentas c ON c.id_cuenta = t.id_cuenta "
                + "LEFT JOIN cuentas relacionada ON relacionada.id_cuenta = t.cuenta_relacionada "
                + "WHERE c.numero_cuenta = ? ORDER BY t.fecha DESC, t.id_transaccion DESC LIMIT 100";
        try (Connection con = Conexion.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, numeroCuenta.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Movimiento m = new Movimiento();
                    m.setFecha(rs.getTimestamp("fecha").toLocalDateTime().toString().replace('T', ' '));
                    m.setTipo(rs.getString("tipo"));
                    m.setMonto(rs.getBigDecimal("monto"));
                    m.setCuentaRelacionada(rs.getString("cuenta_relacionada"));
                    movimientos.add(m);
                }
            }
        }
        return movimientos;
    }

    public void depositar(String numeroCuenta, BigDecimal monto) throws SQLException {
        validarMonto(monto);
        ejecutarOperacionSimple(numeroCuenta, monto, true);
    }

    public void retirar(String numeroCuenta, BigDecimal monto) throws SQLException {
        validarMonto(monto);
        ejecutarOperacionSimple(numeroCuenta, monto, false);
    }

    private void ejecutarOperacionSimple(String numero, BigDecimal monto, boolean deposito) throws SQLException {
        String buscar = "SELECT c.id_cuenta, c.estado, cl.estado AS estado_cliente FROM cuentas c "
                + "JOIN clientes cl ON cl.id_cliente = c.id_cliente WHERE c.numero_cuenta = ? FOR UPDATE";
        String actualizar = deposito
                ? "UPDATE cuentas SET saldo = saldo + ? WHERE id_cuenta = ?"
                : "UPDATE cuentas SET saldo = saldo - ? WHERE id_cuenta = ? AND saldo >= ?";
        String tipo = deposito ? "DEPOSITO" : "RETIRO";
        try (Connection con = Conexion.getConexion()) {
            con.setAutoCommit(false);
            try {
                int id;
                try (PreparedStatement ps = con.prepareStatement(buscar)) {
                    ps.setString(1, numero.trim());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new IllegalArgumentException("La cuenta indicada no existe.");
                        id = rs.getInt("id_cuenta");
                        if (!"ACTIVA".equals(rs.getString("estado")))
                            throw new IllegalArgumentException("No se permiten operaciones en una cuenta inactiva o bloqueada.");
                        if (!deposito && !"Activo".equals(rs.getString("estado_cliente")))
                            throw new IllegalArgumentException("No se puede retirar: el cliente no está activo.");
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(actualizar)) {
                    ps.setBigDecimal(1, monto);
                    ps.setInt(2, id);
                    if (!deposito) ps.setBigDecimal(3, monto);
                    if (ps.executeUpdate() != 1)
                        throw new IllegalArgumentException("Saldo insuficiente para realizar el retiro.");
                }
                registrar(con, id, tipo, monto, null);
                con.commit();
            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    public void transferir(String origen, String destino, BigDecimal monto) throws SQLException {
        validarMonto(monto);
        if (origen == null || destino == null || origen.trim().equals(destino.trim()))
            throw new IllegalArgumentException("Selecciona dos cuentas diferentes.");
        String sql = "SELECT c.id_cuenta, c.numero_cuenta, c.saldo, c.estado, cl.estado AS estado_cliente "
                + "FROM cuentas c JOIN clientes cl ON cl.id_cliente = c.id_cliente "
                + "WHERE c.numero_cuenta IN (?, ?) ORDER BY c.id_cuenta FOR UPDATE";
        try (Connection con = Conexion.getConexion()) {
            con.setAutoCommit(false);
            try {
                Map<String, CuentaBloqueada> cuentas = new HashMap<>();
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, origen.trim());
                    ps.setString(2, destino.trim());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            CuentaBloqueada c = new CuentaBloqueada(rs.getInt("id_cuenta"), rs.getBigDecimal("saldo"), rs.getString("estado"), rs.getString("estado_cliente"));
                            cuentas.put(rs.getString("numero_cuenta"), c);
                        }
                    }
                }
                CuentaBloqueada a = cuentas.get(origen.trim());
                CuentaBloqueada b = cuentas.get(destino.trim());
                if (a == null || b == null) throw new IllegalArgumentException("No se encontró la cuenta origen o destino.");
                if (!"ACTIVA".equals(a.estado) || !"ACTIVA".equals(b.estado))
                    throw new IllegalArgumentException("Ambas cuentas deben estar activas.");
                if (!"Activo".equals(a.estadoCliente))
                    throw new IllegalArgumentException("No se puede transferir: el cliente de la cuenta origen no está activo.");
                if (a.saldo.compareTo(monto) < 0) throw new IllegalArgumentException("Saldo insuficiente en la cuenta origen.");
                try (PreparedStatement debito = con.prepareStatement("UPDATE cuentas SET saldo = saldo - ? WHERE id_cuenta = ?");
                     PreparedStatement credito = con.prepareStatement("UPDATE cuentas SET saldo = saldo + ? WHERE id_cuenta = ?")) {
                    debito.setBigDecimal(1, monto); debito.setInt(2, a.id); debito.executeUpdate();
                    credito.setBigDecimal(1, monto); credito.setInt(2, b.id); credito.executeUpdate();
                }
                registrar(con, a.id, "TRANSFERENCIA_ENVIADA", monto, b.id);
                registrar(con, b.id, "TRANSFERENCIA_RECIBIDA", monto, a.id);
                con.commit();
            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    private void registrar(Connection con, int idCuenta, String tipo, BigDecimal monto, Integer relacionada) throws SQLException {
        String sql = "INSERT INTO transacciones (id_cuenta, tipo, monto, cuenta_relacionada) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCuenta); ps.setString(2, tipo); ps.setBigDecimal(3, monto);
            if (relacionada == null) ps.setNull(4, java.sql.Types.INTEGER); else ps.setInt(4, relacionada);
            ps.executeUpdate();
        }
    }

    private void validarMonto(BigDecimal monto) {
        if (monto == null || monto.scale() > 2 || monto.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("El monto debe ser mayor que cero y tener como máximo dos decimales.");
    }

    private Cuenta mapearCuenta(ResultSet rs) throws SQLException {
        return new Cuenta(rs.getInt("id_cuenta"), rs.getString("numero_cuenta"), rs.getInt("id_cliente"), rs.getBigDecimal("saldo").doubleValue(), rs.getString("estado"));
    }

    private static class CuentaBloqueada {
        final int id; final BigDecimal saldo; final String estado; final String estadoCliente;
        CuentaBloqueada(int id, BigDecimal saldo, String estado, String estadoCliente) {
            this.id = id; this.saldo = saldo; this.estado = estado; this.estadoCliente = estadoCliente;
        }
    }
}
