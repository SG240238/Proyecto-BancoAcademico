import java.sql.SQLException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;

@WebServlet("/admin/reportes/total-retirado")
public class ReporteTotalRetiradoServlet
        extends AbstractReporteAdminServlet {

    @Override
    protected String getTituloReporte() {
        return "Total retirado";
    }

    @Override
    protected String getVistaReporte() {
        return "/admin/reporte-total-retirado.jsp";
    }

    @Override
    protected void cargarReporte(HttpServletRequest request)
            throws SQLException {
        request.setAttribute(
                "resumen", administradorDAO.totalRetirado());
    }
}
