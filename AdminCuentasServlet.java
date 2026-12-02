import java.io.IOException;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/cuentas")
public class AdminCuentasServlet extends HttpServlet {

    private final AdministradorDAO administradorDAO =
            new AdministradorDAO();

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute(
                    "cuentas", administradorDAO.listarCuentas());
        } catch (SQLException e) {
            getServletContext().log("Error al listar cuentas.", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            request.setAttribute(
                    "error", "No se pudieron cargar las cuentas.");
        }

        request.getRequestDispatcher(
                "/admin/cuentas.jsp").forward(request, response);
    }
}
