import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/cliente/movimientos")
public class ClienteMovimientosServlet extends ClienteServletBase {

    private final ClienteCuentaDAO cuentaDAO = new ClienteCuentaDAO();
    private final ClienteMovimientoDAO movimientoDAO =
            new ClienteMovimientoDAO();

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        String usuario = obtenerUsuarioCliente(request, response);
        if (usuario == null) {
            return;
        }

        String numeroCuenta = request.getParameter("numeroCuenta");
        request.setAttribute("numeroCuenta", numeroCuenta);
        request.setAttribute("movimientos", Collections.emptyList());

        try {
            request.setAttribute(
                    "cuentas", cuentaDAO.listarCuentas(usuario));
            if (numeroCuenta != null && !numeroCuenta.trim().isEmpty()) {
                List<Transaccion> movimientos =
                        movimientoDAO.listarMovimientos(
                                usuario, numeroCuenta);
                request.setAttribute("movimientos", movimientos);
            }
        } catch (SecurityException e) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute("error", "Cuenta no autorizada.");
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("error", e.getMessage());
        } catch (SQLException e) {
            getServletContext().log(
                    "Error al consultar movimientos del cliente.", e);
            registrarError(request, response,
                    "No se pudieron cargar los movimientos.");
        }

        request.getRequestDispatcher(
                "/cliente/movimientos.jsp").forward(request, response);
    }
}
