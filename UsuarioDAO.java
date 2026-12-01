import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {

    public Usuario autenticar(String usuario, String password) {

        String sql = "SELECT * FROM usuarios "
                + "WHERE usuario = ? AND password = ? AND estado = 'ACTIVO'";

        try (Connection con = Conexion.getConnection()) {

            if (con == null) {
                return null;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, usuario);
                ps.setString(2, password);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        Usuario u = new Usuario();

                        u.setIdUsuario(rs.getInt("id_usuario"));
                        u.setUsuario(rs.getString("usuario"));
                        u.setPassword(rs.getString("password"));
                        u.setRol(rs.getString("rol"));
                        u.setEstado(rs.getString("estado"));

                        return u;
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al autenticar usuario: " + e.getMessage());
        }

        return null;
    }
}