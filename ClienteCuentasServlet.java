import java.io.IOException;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/cliente/cuentas")
public class ClienteCuentasServlet extends ClienteServletBase {

    private final ClienteCuentaDAO cuentaDAO = new ClienteCuentaDAO();

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        String usuario = obtenerUsuarioCliente(request, response);
        if (usuario == null) {
            return;
        }

        try {
            request.setAttribute(
                    "cuentas", cuentaDAO.listarCuentas(usuario));
        } catch (SQLException e) {
            getServletContext().log(
                    "Error al listar cuentas del cliente.", e);
            registrarError(request, response,
                    "No se pudieron cargar tus cuentas.");
        } catch (SecurityException e) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute(
                    "error", "No se pudo asociar la sesión a un cliente.");
        }

        request.getRequestDispatcher(
                "/cliente/cuentas.jsp").forward(request, response);
    }
}
