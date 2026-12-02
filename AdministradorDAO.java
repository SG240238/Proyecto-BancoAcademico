import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AdministradorDAO {

    private static final String SQL_CLIENTES =
            "SELECT id_cliente, codigo_cliente, dui, nombre_completo, "
                    + "telefono, correo_electronico, direccion, estado "
                    + "FROM clientes ORDER BY id_cliente";

    private static final String SQL_BUSCAR_CLIENTE =
            "SELECT id_cliente, codigo_cliente, dui, nombre_completo, "
                    + "telefono, correo_electronico, direccion, estado "
                    + "FROM clientes WHERE id_cliente = ?";

    private static final String SQL_INSERTAR_CLIENTE =
            "INSERT INTO clientes "
                    + "(codigo_cliente, dui, nombre_completo, telefono, "
                    + "correo_electronico, direccion, estado) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_CUENTAS =
            "SELECT ca.numero_cuenta, cl.nombre_completo AS nombre_cliente, "
                    + "ca.saldo, ca.estado "
                    + "FROM cuentas ca "
                    + "INNER JOIN clientes cl ON ca.id_cliente = cl.id_cliente "
                    + "ORDER BY ca.numero_cuenta";

    private static final String SQL_CUENTAS_POR_ESTADO =
            "SELECT ca.numero_cuenta, cl.nombre_completo AS nombre_cliente, "
                    + "ca.saldo, ca.estado "
                    + "FROM cuentas ca "
                    + "INNER JOIN clientes cl ON ca.id_cliente = cl.id_cliente "
                    + "WHERE ca.estado = ? ORDER BY ca.numero_cuenta";

    private static final String SQL_HISTORIAL =
            "SELECT t.id_transaccion, t.id_cuenta, c.numero_cuenta, t.tipo, "
                    + "t.monto, t.cuenta_relacionada, "
                    + "COALESCE(cr.numero_cuenta, '-') AS numero_cuenta_relacionada, "
                    + "t.fecha "
                    + "FROM transacciones t "
                    + "INNER JOIN cuentas c ON t.id_cuenta = c.id_cuenta "
                    + "LEFT JOIN cuentas cr "
                    + "ON t.cuenta_relacionada = cr.id_cuenta "
                    + "ORDER BY t.fecha DESC, t.id_transaccion DESC";

    private static final String SQL_HISTORIAL_POR_CUENTA =
            "SELECT t.id_transaccion, t.id_cuenta, c.numero_cuenta, t.tipo, "
                    + "t.monto, t.cuenta_relacionada, "
                    + "COALESCE(cr.numero_cuenta, '-') AS numero_cuenta_relacionada, "
                    + "t.fecha "
                    + "FROM transacciones t "
                    + "INNER JOIN cuentas c ON t.id_cuenta = c.id_cuenta "
                    + "LEFT JOIN cuentas cr "
                    + "ON t.cuenta_relacionada = cr.id_cuenta "
                    + "WHERE c.numero_cuenta = ? "
                    + "ORDER BY t.fecha DESC, t.id_transaccion DESC";

    private static final String SQL_TOTAL_TRANSACCIONES =
            "SELECT COALESCE(SUM(monto), 0.00) AS total, "
                    + "COUNT(*) AS cantidad "
                    + "FROM transacciones WHERE tipo = ?";

    public List<Cliente> listarClientes() throws SQLException {
        List<Cliente> clientes = new ArrayList<Cliente>();

        try (Connection conexion = Conexion.getConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(SQL_CLIENTES);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                clientes.add(mapearCliente(resultado));
            }
        }

        return clientes;
    }

    public Cliente buscarCliente(int idCliente) throws SQLException {
        try (Connection conexion = Conexion.getConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(SQL_BUSCAR_CLIENTE)) {
            sentencia.setInt(1, idCliente);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return mapearCliente(resultado);
                }
            }
        }

        return null;
    }

    public int insertarCliente(Cliente cliente) throws SQLException {
        try (Connection conexion = Conexion.getConexion();
                PreparedStatement sentencia = conexion.prepareStatement(
                        SQL_INSERTAR_CLIENTE,
                        Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, cliente.getCodigoCliente());
            sentencia.setString(2, cliente.getDui());
            sentencia.setString(3, cliente.getNombreCompleto());
            sentencia.setString(4, cliente.getTelefono());
            sentencia.setString(5, cliente.getCorreoElectronico());
            sentencia.setString(6, cliente.getDireccion());
            sentencia.setString(7, cliente.getEstado());
            sentencia.executeUpdate();

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getInt(1);
                }
            }
        }

        return -1;
    }

    public List<CuentaReporte> listarCuentas() throws SQLException {
        List<CuentaReporte> cuentas = new ArrayList<CuentaReporte>();

        try (Connection conexion = Conexion.getConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(SQL_CUENTAS);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                cuentas.add(mapearCuenta(resultado));
            }
        }

        return cuentas;
    }

    public List<CuentaReporte> listarCuentasActivas() throws SQLException {
        return listarCuentasPorEstado("ACTIVA");
    }

    public List<CuentaReporte> listarCuentasBloqueadas() throws SQLException {
        return listarCuentasPorEstado("BLOQUEADA");
    }

    public List<Cliente> listarClientesRegistrados() throws SQLException {
        return listarClientes();
    }

    public List<Transaccion> listarHistorialTransacciones()
            throws SQLException {
        return ejecutarConsultaTransacciones(SQL_HISTORIAL, null);
    }

    public List<Transaccion> listarTransaccionesPorCuenta(
            String numeroCuenta) throws SQLException {
        if (numeroCuenta == null || numeroCuenta.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El número de cuenta es obligatorio.");
        }

        return ejecutarConsultaTransacciones(
                SQL_HISTORIAL_POR_CUENTA, numeroCuenta.trim());
    }

    public ResumenReporte totalDepositado() throws SQLException {
        return obtenerResumen("DEPOSITO");
    }

    public ResumenReporte totalRetirado() throws SQLException {
        return obtenerResumen("RETIRO");
    }

    public ResumenReporte totalTransferido() throws SQLException {
        return obtenerResumen("TRANSFERENCIA_ENVIADA");
    }

    private List<CuentaReporte> listarCuentasPorEstado(String estado)
            throws SQLException {
        List<CuentaReporte> cuentas = new ArrayList<CuentaReporte>();

        try (Connection conexion = Conexion.getConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(SQL_CUENTAS_POR_ESTADO)) {
            sentencia.setString(1, estado);

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    cuentas.add(mapearCuenta(resultado));
                }
            }
        }

        return cuentas;
    }

    private List<Transaccion> ejecutarConsultaTransacciones(
            String sql, String numeroCuenta) throws SQLException {
        List<Transaccion> transacciones = new ArrayList<Transaccion>();

        try (Connection conexion = Conexion.getConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            if (numeroCuenta != null) {
                sentencia.setString(1, numeroCuenta);
            }

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    transacciones.add(mapearTransaccion(resultado));
                }
            }
        }

        return transacciones;
    }

    private ResumenReporte obtenerResumen(String tipo)
            throws SQLException {
        try (Connection conexion = Conexion.getConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(SQL_TOTAL_TRANSACCIONES)) {
            sentencia.setString(1, tipo);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return new ResumenReporte(
                            tipo,
                            resultado.getBigDecimal("total"),
                            resultado.getInt("cantidad"));
                }
            }
        }

        throw new SQLException(
                "La consulta del resumen no devolvió resultados.");
    }

    private Cliente mapearCliente(ResultSet resultado) throws SQLException {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(resultado.getInt("id_cliente"));
        cliente.setCodigoCliente(resultado.getString("codigo_cliente"));
        cliente.setDui(resultado.getString("dui"));
        cliente.setNombreCompleto(resultado.getString("nombre_completo"));
        cliente.setTelefono(resultado.getString("telefono"));
        cliente.setCorreoElectronico(
                resultado.getString("correo_electronico"));
        cliente.setDireccion(resultado.getString("direccion"));
        cliente.setEstado(resultado.getString("estado"));
        return cliente;
    }

    private CuentaReporte mapearCuenta(ResultSet resultado)
            throws SQLException {
        CuentaReporte cuenta = new CuentaReporte();
        cuenta.setNumeroCuenta(resultado.getString("numero_cuenta"));
        cuenta.setNombreCliente(resultado.getString("nombre_cliente"));
        cuenta.setSaldo(resultado.getBigDecimal("saldo"));
        cuenta.setEstado(resultado.getString("estado"));
        return cuenta;
    }

    private Transaccion mapearTransaccion(ResultSet resultado)
            throws SQLException {
        Transaccion transaccion = new Transaccion();
        transaccion.setIdTransaccion(
                resultado.getInt("id_transaccion"));
        transaccion.setIdCuenta(resultado.getInt("id_cuenta"));
        transaccion.setNumeroCuenta(
                resultado.getString("numero_cuenta"));
        transaccion.setTipo(resultado.getString("tipo"));
        transaccion.setMonto(resultado.getBigDecimal("monto"));

        int idCuentaRelacionada =
                resultado.getInt("cuenta_relacionada");
        transaccion.setIdCuentaRelacionada(
                resultado.wasNull() ? null : idCuentaRelacionada);
        transaccion.setNumeroCuentaRelacionada(
                resultado.getString("numero_cuenta_relacionada"));
        transaccion.setFecha(resultado.getTimestamp("fecha"));
        return transaccion;
    }
}
