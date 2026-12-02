import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/cliente/operaciones")
public class ClienteOperacionesServlet extends ClienteServletBase {

    private final ClienteCuentaDAO cuentaDAO = new ClienteCuentaDAO();
    private final ClienteOperacionDAO operacionDAO =
            new ClienteOperacionDAO();

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        String usuario = obtenerUsuarioCliente(request, response);
        if (usuario == null) {
            return;
        }

        cargarCuentas(request, response, usuario);
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            request.setAttribute(
                    "mensaje", sesion.getAttribute("clienteMensaje"));
            request.setAttribute(
                    "error", sesion.getAttribute("clienteError"));
            sesion.removeAttribute("clienteMensaje");
            sesion.removeAttribute("clienteError");
        }
        request.getRequestDispatcher(
                "/cliente/operaciones.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        String usuario = obtenerUsuarioCliente(request, response);
        if (usuario == null) {
            return;
        }

        request.setCharacterEncoding("UTF-8");
        try {
            String accion = request.getParameter("accion");
            BigDecimal monto = leerMonto(request.getParameter("monto"));
            if ("depositar".equals(accion)) {
                operacionDAO.depositar(
                        usuario, request.getParameter("numeroCuenta"), monto);
            } else if ("retirar".equals(accion)) {
                operacionDAO.retirar(
                        usuario, request.getParameter("numeroCuenta"), monto);
            } else if ("transferir".equals(accion)) {
                operacionDAO.transferir(
                        usuario,
                        request.getParameter("numeroOrigen"),
                        request.getParameter("numeroDestino"),
                        monto);
            } else {
                throw new IllegalArgumentException(
                        "La operación solicitada no es válida.");
            }

            request.getSession().setAttribute(
                    "clienteMensaje", "Operación registrada correctamente.");
        } catch (SecurityException e) {
            request.getSession().setAttribute(
                    "clienteError",
                    "No tienes autorización para operar en esa cuenta.");
        } catch (IllegalArgumentException e) {
            request.getSession().setAttribute(
                    "clienteError", e.getMessage());
        } catch (SQLException e) {
            getServletContext().log(
                    "Error al ejecutar operación del cliente.", e);
            request.getSession().setAttribute(
                    "clienteError",
                    "No se pudo completar la operación.");
        }

        response.sendRedirect(
                request.getContextPath() + "/cliente/operaciones");
    }

    private void cargarCuentas(HttpServletRequest request,
            HttpServletResponse response, String usuario) {
        try {
            List<ClienteCuenta> cuentas =
                    cuentaDAO.listarCuentas(usuario);
            request.setAttribute("cuentas", cuentas);
        } catch (SecurityException e) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute(
                    "error", "No se pudo asociar la sesión a un cliente.");
        } catch (SQLException e) {
            getServletContext().log(
                    "Error al cargar cuentas para las operaciones.", e);
            registrarError(request, response,
                    "No se pudieron cargar tus cuentas.");
        }
    }

    private BigDecimal leerMonto(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El monto es obligatorio.");
        }

        try {
            return new BigDecimal(valor.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "El monto no tiene un formato válido.");
        }
    }
}
