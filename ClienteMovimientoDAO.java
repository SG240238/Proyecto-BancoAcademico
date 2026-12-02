import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteMovimientoDAO {

    private static final String SQL_CUENTA_PROPIA =
            "SELECT id_cuenta FROM cuentas "
                    + "WHERE id_cliente = ? AND numero_cuenta = ?";

    private static final String SQL_MOVIMIENTOS =
            "SELECT t.id_transaccion, t.id_cuenta, c.numero_cuenta, t.tipo, "
                    + "t.monto, t.cuenta_relacionada, "
                    + "COALESCE(cr.numero_cuenta, '-') AS numero_cuenta_relacionada, "
                    + "t.fecha "
                    + "FROM transacciones t "
                    + "INNER JOIN cuentas c ON c.id_cuenta = t.id_cuenta "
                    + "LEFT JOIN cuentas cr "
                    + "ON cr.id_cuenta = t.cuenta_relacionada "
                    + "WHERE c.id_cliente = ? AND c.numero_cuenta = ? "
                    + "ORDER BY t.fecha DESC, t.id_transaccion DESC";

    private final ClienteSesionDAO clienteSesionDAO =
            new ClienteSesionDAO();

    public List<Transaccion> listarMovimientos(String usuario,
            String numeroCuenta) throws SQLException {
        ClienteCuentaDAO.validarNumeroCuenta(numeroCuenta);
        List<Transaccion> movimientos = new ArrayList<Transaccion>();

        try (Connection conexion = Conexion.getConexion()) {
            int idCliente = clienteSesionDAO.obtenerIdCliente(conexion, usuario);
            verificarCuentaPropia(conexion, idCliente, numeroCuenta.trim());

            try (PreparedStatement sentencia =
                    conexion.prepareStatement(SQL_MOVIMIENTOS)) {
                sentencia.setInt(1, idCliente);
                sentencia.setString(2, numeroCuenta.trim());

                try (ResultSet resultado = sentencia.executeQuery()) {
                    while (resultado.next()) {
                        movimientos.add(mapearMovimiento(resultado));
                    }
                }
            }
        }

        return movimientos;
    }

    private void verificarCuentaPropia(Connection conexion, int idCliente,
            String numeroCuenta) throws SQLException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(SQL_CUENTA_PROPIA)) {
            sentencia.setInt(1, idCliente);
            sentencia.setString(2, numeroCuenta);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    throw new SecurityException("Cuenta no autorizada.");
                }
            }
        }
    }

    private Transaccion mapearMovimiento(ResultSet resultado)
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
