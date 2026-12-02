import java.io.IOException;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/cliente")
public class AdminClienteDetalleServlet extends HttpServlet {

    private final AdministradorDAO administradorDAO =
            new AdministradorDAO();

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        int idCliente;
        try {
            idCliente = Integer.parseInt(request.getParameter("id"));
            if (idCliente <= 0) {
                throw new NumberFormatException("El id debe ser positivo.");
            }
        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "El identificador del cliente no es válido.");
            return;
        }

        try {
            Cliente cliente = administradorDAO.buscarCliente(idCliente);
            if (cliente == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "No se encontró el cliente solicitado.");
                return;
            }
            request.setAttribute("cliente", cliente);
        } catch (SQLException e) {
            getServletContext().log(
                    "Error al consultar el cliente " + idCliente + ".", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            request.setAttribute(
                    "error", "No se pudo cargar la información del cliente.");
        }

        request.getRequestDispatcher(
                "/admin/cliente.jsp").forward(request, response);
    }
}
