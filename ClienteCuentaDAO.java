import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteCuentaDAO {

    private static final String SQL_LISTAR_CUENTAS =
            "SELECT id_cuenta, numero_cuenta, saldo, estado "
                    + "FROM cuentas WHERE id_cliente = ? "
                    + "ORDER BY numero_cuenta";

    private static final String SQL_BUSCAR_CUENTA_PROPIA =
            "SELECT id_cuenta, numero_cuenta, saldo, estado "
                    + "FROM cuentas WHERE id_cliente = ? AND numero_cuenta = ?";

    private final ClienteSesionDAO clienteSesionDAO =
            new ClienteSesionDAO();

    public List<ClienteCuenta> listarCuentas(String usuario)
            throws SQLException {
        List<ClienteCuenta> cuentas = new ArrayList<ClienteCuenta>();

        try (Connection conexion = Conexion.getConexion()) {
            int idCliente = clienteSesionDAO.obtenerIdCliente(conexion, usuario);

            try (PreparedStatement sentencia =
                    conexion.prepareStatement(SQL_LISTAR_CUENTAS)) {
                sentencia.setInt(1, idCliente);

                try (ResultSet resultado = sentencia.executeQuery()) {
                    while (resultado.next()) {
                        cuentas.add(mapearCuenta(resultado));
                    }
                }
            }
        }

        return cuentas;
    }

    public ClienteCuenta buscarCuentaPropia(String usuario,
            String numeroCuenta) throws SQLException {
        validarNumeroCuenta(numeroCuenta);

        try (Connection conexion = Conexion.getConexion()) {
            int idCliente = clienteSesionDAO.obtenerIdCliente(conexion, usuario);

            try (PreparedStatement sentencia =
                    conexion.prepareStatement(SQL_BUSCAR_CUENTA_PROPIA)) {
                sentencia.setInt(1, idCliente);
                sentencia.setString(2, numeroCuenta.trim());

                try (ResultSet resultado = sentencia.executeQuery()) {
                    return resultado.next() ? mapearCuenta(resultado) : null;
                }
            }
        }
    }

    static void validarNumeroCuenta(String numeroCuenta) {
        if (numeroCuenta == null || numeroCuenta.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El número de cuenta es obligatorio.");
        }
    }

    private ClienteCuenta mapearCuenta(ResultSet resultado)
            throws SQLException {
        ClienteCuenta cuenta = new ClienteCuenta();
        cuenta.setIdCuenta(resultado.getInt("id_cuenta"));
        cuenta.setNumeroCuenta(resultado.getString("numero_cuenta"));
        cuenta.setSaldo(resultado.getBigDecimal("saldo"));
        cuenta.setEstado(resultado.getString("estado"));
        return cuenta;
    }
}
