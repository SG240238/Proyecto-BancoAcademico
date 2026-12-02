import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ClienteOperacionDAO {

    private static final String SQL_CUENTA_ORIGEN =
            "SELECT c.id_cuenta, c.numero_cuenta, c.saldo, c.estado, "
                    + "cl.estado AS estado_cliente "
                    + "FROM cuentas c "
                    + "INNER JOIN clientes cl ON cl.id_cliente = c.id_cliente "
                    + "WHERE c.id_cliente = ? AND c.numero_cuenta = ? "
                    + "FOR UPDATE";

    private static final String SQL_CUENTAS_TRANSFERENCIA =
            "SELECT c.id_cuenta, c.numero_cuenta, c.id_cliente, c.saldo, "
                    + "c.estado, cl.estado AS estado_cliente "
                    + "FROM cuentas c "
                    + "INNER JOIN clientes cl ON cl.id_cliente = c.id_cliente "
                    + "WHERE c.numero_cuenta IN (?, ?) "
                    + "ORDER BY c.id_cuenta FOR UPDATE";

    private static final String SQL_CUENTA_DESTINO =
            "SELECT c.id_cuenta, c.numero_cuenta, c.estado "
                    + "FROM cuentas c WHERE c.numero_cuenta = ? FOR UPDATE";

    private static final String SQL_DEPOSITAR =
            "UPDATE cuentas SET saldo = saldo + ? "
                    + "WHERE id_cuenta = ? AND estado = 'ACTIVA'";

    private static final String SQL_RETIRAR =
            "UPDATE cuentas SET saldo = saldo - ? "
                    + "WHERE id_cuenta = ? AND estado = 'ACTIVA' AND saldo >= ?";

    private static final String SQL_DEBITAR_TRANSFERENCIA =
            "UPDATE cuentas SET saldo = saldo - ? "
                    + "WHERE id_cuenta = ? AND estado = 'ACTIVA' AND saldo >= ?";

    private static final String SQL_ACREDITAR_TRANSFERENCIA =
            "UPDATE cuentas SET saldo = saldo + ? "
                    + "WHERE id_cuenta = ? AND estado = 'ACTIVA'";

    private static final String SQL_INSERTAR_TRANSACCION =
            "INSERT INTO transacciones "
                    + "(id_cuenta, tipo, monto, cuenta_relacionada) "
                    + "VALUES (?, ?, ?, ?)";

    private final ClienteSesionDAO clienteSesionDAO =
            new ClienteSesionDAO();

    public void depositar(String usuario, String numeroCuenta,
            BigDecimal monto) throws SQLException {
        ClienteCuentaDAO.validarNumeroCuenta(numeroCuenta);
        BigDecimal montoValidado = validarMonto(monto);

        try (Connection conexion = Conexion.getConexion()) {
            conexion.setAutoCommit(false);

            try {
                int idCliente =
                        clienteSesionDAO.obtenerIdCliente(conexion, usuario);
                CuentaOperacion origen = buscarCuentaOrigen(conexion,
                        idCliente, numeroCuenta.trim());
                validarCuentaOrigen(origen);

                ejecutarActualizacion(conexion, SQL_DEPOSITAR,
                        montoValidado, origen.idCuenta, null);
                registrarTransaccion(conexion, origen.idCuenta,
                        "DEPOSITO", montoValidado, null);
                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                revertir(conexion, e);
                throw e;
            }
        }
    }

    public void retirar(String usuario, String numeroCuenta,
            BigDecimal monto) throws SQLException {
        ClienteCuentaDAO.validarNumeroCuenta(numeroCuenta);
        BigDecimal montoValidado = validarMonto(monto);

        try (Connection conexion = Conexion.getConexion()) {
            conexion.setAutoCommit(false);

            try {
                int idCliente =
                        clienteSesionDAO.obtenerIdCliente(conexion, usuario);
                CuentaOperacion origen = buscarCuentaOrigen(conexion,
                        idCliente, numeroCuenta.trim());
                validarCuentaOrigen(origen);
                verificarSaldo(origen.saldo, montoValidado);

                ejecutarActualizacion(conexion, SQL_RETIRAR,
                        montoValidado, origen.idCuenta, montoValidado);
                registrarTransaccion(conexion, origen.idCuenta,
                        "RETIRO", montoValidado, null);
                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                revertir(conexion, e);
                throw e;
            }
        }
    }

    public void transferir(String usuario, String numeroOrigen,
            String numeroDestino, BigDecimal monto) throws SQLException {
        ClienteCuentaDAO.validarNumeroCuenta(numeroOrigen);
        ClienteCuentaDAO.validarNumeroCuenta(numeroDestino);
        BigDecimal montoValidado = validarMonto(monto);
        String origenNormalizado = numeroOrigen.trim();
        String destinoNormalizado = numeroDestino.trim();

        if (origenNormalizado.equalsIgnoreCase(destinoNormalizado)) {
            throw new IllegalArgumentException(
                    "La cuenta origen y destino deben ser distintas.");
        }

        try (Connection conexion = Conexion.getConexion()) {
            conexion.setAutoCommit(false);

            try {
                int idCliente =
                        clienteSesionDAO.obtenerIdCliente(conexion, usuario);
                CuentaOperacion[] cuentas = buscarCuentasTransferencia(
                        conexion, idCliente, origenNormalizado,
                        destinoNormalizado);
                CuentaOperacion origen = cuentas[0];
                CuentaOperacion destino = cuentas[1];

                validarCuentaOrigen(origen);
                if (destino == null) {
                    throw new IllegalArgumentException(
                            "La cuenta destino no existe o no está disponible.");
                }
                if (origen.idCuenta == destino.idCuenta) {
                    throw new IllegalArgumentException(
                            "La cuenta origen y destino deben ser distintas.");
                }
                if (!"ACTIVA".equals(destino.estado)) {
                    throw new IllegalArgumentException(
                            "La cuenta destino no está activa.");
                }
                verificarSaldo(origen.saldo, montoValidado);

                ejecutarActualizacion(conexion, SQL_DEBITAR_TRANSFERENCIA,
                        montoValidado, origen.idCuenta, montoValidado);
                ejecutarActualizacion(conexion, SQL_ACREDITAR_TRANSFERENCIA,
                        montoValidado, destino.idCuenta, null);
                registrarTransaccion(conexion, origen.idCuenta,
                        "TRANSFERENCIA_ENVIADA", montoValidado,
                        destino.idCuenta);
                registrarTransaccion(conexion, destino.idCuenta,
                        "TRANSFERENCIA_RECIBIDA", montoValidado,
                        origen.idCuenta);
                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                revertir(conexion, e);
                throw e;
            }
        }
    }

    private CuentaOperacion buscarCuentaOrigen(Connection conexion,
            int idCliente, String numeroCuenta) throws SQLException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(SQL_CUENTA_ORIGEN)) {
            sentencia.setInt(1, idCliente);
            sentencia.setString(2, numeroCuenta);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    throw new SecurityException("Cuenta no autorizada.");
                }

                return new CuentaOperacion(
                        resultado.getInt("id_cuenta"),
                        resultado.getString("numero_cuenta"),
                        resultado.getBigDecimal("saldo"),
                        resultado.getString("estado"),
                        resultado.getString("estado_cliente"));
            }
        }
    }

    private CuentaOperacion[] buscarCuentasTransferencia(
            Connection conexion, int idCliente, String numeroOrigen,
            String numeroDestino) throws SQLException {
        CuentaOperacion origen = null;
        CuentaOperacion destino = null;

        try (PreparedStatement sentencia =
                conexion.prepareStatement(SQL_CUENTAS_TRANSFERENCIA)) {
            sentencia.setString(1, numeroOrigen);
            sentencia.setString(2, numeroDestino);

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    CuentaOperacion cuenta = new CuentaOperacion(
                            resultado.getInt("id_cuenta"),
                            resultado.getString("numero_cuenta"),
                            resultado.getBigDecimal("saldo"),
                            resultado.getString("estado"),
                            resultado.getString("estado_cliente"));
                    if (numeroOrigen.equalsIgnoreCase(
                            cuenta.numeroCuenta)) {
                        if (resultado.getInt("id_cliente") == idCliente) {
                            origen = cuenta;
                        }
                    } else if (numeroDestino.equalsIgnoreCase(
                            cuenta.numeroCuenta)) {
                        destino = cuenta;
                    }
                }
            }
        }

        if (origen == null) {
            throw new SecurityException("Cuenta no autorizada.");
        }

        return new CuentaOperacion[] { origen, destino };
    }

    private void validarCuentaOrigen(CuentaOperacion cuenta) {
        if (cuenta == null) {
            throw new SecurityException("Cuenta no autorizada.");
        }
        if (!"Activo".equals(cuenta.estadoCliente)) {
            throw new IllegalArgumentException(
                    "El cliente está inactivo y no puede operar.");
        }
        if (!"ACTIVA".equals(cuenta.estado)) {
            throw new IllegalArgumentException(
                    "La cuenta no está activa.");
        }
    }

    private BigDecimal validarMonto(BigDecimal monto) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0
                || monto.stripTrailingZeros().scale() > 2
                || monto.compareTo(new BigDecimal("9999999999.99")) > 0) {
            throw new IllegalArgumentException(
                    "El monto debe ser positivo y tener hasta dos decimales.");
        }
        return monto.setScale(2);
    }

    private void verificarSaldo(BigDecimal saldo, BigDecimal monto) {
        if (saldo.compareTo(monto) < 0) {
            throw new IllegalArgumentException(
                    "Saldo insuficiente.");
        }
    }

    private void ejecutarActualizacion(Connection conexion, String sql,
            BigDecimal monto, int idCuenta, BigDecimal montoCondicion)
            throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setBigDecimal(1, monto);
            sentencia.setInt(2, idCuenta);
            if (montoCondicion != null) {
                sentencia.setBigDecimal(3, montoCondicion);
            }
            if (sentencia.executeUpdate() != 1) {
                throw new IllegalArgumentException(
                        "La cuenta no está disponible para esta operación.");
            }
        }
    }

    private void registrarTransaccion(Connection conexion, int idCuenta,
            String tipo, BigDecimal monto, Integer cuentaRelacionada)
            throws SQLException {
        try (PreparedStatement sentencia =
                conexion.prepareStatement(SQL_INSERTAR_TRANSACCION)) {
            sentencia.setInt(1, idCuenta);
            sentencia.setString(2, tipo);
            sentencia.setBigDecimal(3, monto);
            if (cuentaRelacionada == null) {
                sentencia.setNull(4, java.sql.Types.INTEGER);
            } else {
                sentencia.setInt(4, cuentaRelacionada);
            }
            sentencia.executeUpdate();
        }
    }

    private void revertir(Connection conexion, Exception original) {
        try {
            conexion.rollback();
        } catch (SQLException rollbackError) {
            original.addSuppressed(rollbackError);
        }
    }

    private static final class CuentaOperacion {
        private final int idCuenta;
        private final String numeroCuenta;
        private final BigDecimal saldo;
        private final String estado;
        private final String estadoCliente;

        private CuentaOperacion(int idCuenta, String numeroCuenta,
                BigDecimal saldo, String estado, String estadoCliente) {
            this.idCuenta = idCuenta;
            this.numeroCuenta = numeroCuenta;
            this.saldo = saldo;
            this.estado = estado;
            this.estadoCliente = estadoCliente;
        }
    }
}
