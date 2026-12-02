import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/cliente/saldo")
public class ClienteSaldoServlet extends ClienteServletBase {

    private final ClienteCuentaDAO cuentaDAO = new ClienteCuentaDAO();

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

        try {
            List<ClienteCuenta> cuentas =
                    cuentaDAO.listarCuentas(usuario);
            request.setAttribute("cuentas", cuentas);

            if (numeroCuenta != null && !numeroCuenta.trim().isEmpty()) {
                ClienteCuenta cuenta =
                        cuentaDAO.buscarCuentaPropia(usuario, numeroCuenta);
                if (cuenta == null) {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    request.setAttribute(
                            "error", "Cuenta no autorizada.");
                } else {
                    request.setAttribute("cuenta", cuenta);
                }
            }
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("error", e.getMessage());
        } catch (SecurityException e) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute(
                    "error", "No se pudo asociar la sesión a un cliente.");
        } catch (SQLException e) {
            getServletContext().log(
                    "Error al consultar saldo del cliente.", e);
            registrarError(request, response,
                    "No se pudo consultar el saldo.");
        }

        request.getRequestDispatcher(
                "/cliente/saldo.jsp").forward(request, response);
    }
}
