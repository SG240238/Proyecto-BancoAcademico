import java.io.IOException;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/clientes")
public class AdminClientesServlet extends HttpServlet {

    private final AdministradorDAO administradorDAO =
            new AdministradorDAO();

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute(
                    "clientes", administradorDAO.listarClientes());
        } catch (SQLException e) {
            getServletContext().log("Error al listar clientes.", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            request.setAttribute(
                    "error", "No se pudieron cargar los clientes.");
        }

        request.getRequestDispatcher(
                "/admin/clientes.jsp").forward(request, response);
    }
}
