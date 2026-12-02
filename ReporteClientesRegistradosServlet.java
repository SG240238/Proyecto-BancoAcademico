import java.sql.SQLException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;

@WebServlet("/admin/reportes/clientes-registrados")
public class ReporteClientesRegistradosServlet
        extends AbstractReporteAdminServlet {

    @Override
    protected String getTituloReporte() {
        return "Clientes registrados";
    }

    @Override
    protected String getVistaReporte() {
        return "/admin/reporte-clientes.jsp";
    }

    @Override
    protected void cargarReporte(HttpServletRequest request)
            throws SQLException {
        request.setAttribute(
                "clientes", administradorDAO.listarClientesRegistrados());
    }
}
