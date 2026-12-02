import java.io.IOException;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public abstract class AbstractReporteAdminServlet extends HttpServlet {

    protected final AdministradorDAO administradorDAO =
            new AdministradorDAO();

    protected abstract String getTituloReporte();

    protected abstract String getVistaReporte();

    protected abstract void cargarReporte(HttpServletRequest request)
            throws SQLException;

    @Override
    protected final void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("tituloReporte", getTituloReporte());
        try {
            cargarReporte(request);
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("error", e.getMessage());
        } catch (SQLException e) {
            getServletContext().log(
                    "Error al generar " + getTituloReporte() + ".", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            request.setAttribute(
                    "error", "No se pudo generar el reporte solicitado.");
        }

        request.getRequestDispatcher(getVistaReporte())
                .forward(request, response);
    }
}
