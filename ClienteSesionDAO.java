import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ClienteSesionDAO {

    private static final String SQL_CLIENTE_DE_USUARIO =
            "SELECT id_cliente FROM usuarios "
                    + "WHERE usuario = ? AND rol = ? AND estado = 'ACTIVO' "
                    + "AND id_cliente IS NOT NULL";

    public int obtenerIdCliente(String usuario) throws SQLException {
        try (Connection conexion = Conexion.getConexion()) {
            return obtenerIdCliente(conexion, usuario);
        }
    }

    int obtenerIdCliente(Connection conexion, String usuario)
            throws SQLException {
        if (usuario == null || usuario.trim().isEmpty()) {
            throw new SecurityException(
                    "La sesión no está asociada a un cliente.");
        }

        try (PreparedStatement sentencia =
                conexion.prepareStatement(SQL_CLIENTE_DE_USUARIO)) {
            sentencia.setString(1, usuario.trim());
            sentencia.setString(2, "CLIENTE");

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    throw new SecurityException(
                            "La sesión no está asociada a un cliente.");
                }

                int idCliente = resultado.getInt("id_cliente");
                if (resultado.wasNull()) {
                    throw new SecurityException(
                            "La sesión no está asociada a un cliente.");
                }
                if (resultado.next()) {
                    throw new SQLException(
                            "El usuario está vinculado a más de un cliente.");
                }

                return idCliente;
            }
        }
    }
}
