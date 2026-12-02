import java.sql.SQLException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;

@WebServlet("/admin/reportes/total-transferido")
public class ReporteTotalTransferidoServlet
        extends AbstractReporteAdminServlet {

    @Override
    protected String getTituloReporte() {
        return "Total transferido";
    }

    @Override
    protected String getVistaReporte() {
        return "/admin/reporte-total-transferido.jsp";
    }

    @Override
    protected void cargarReporte(HttpServletRequest request)
            throws SQLException {
        request.setAttribute(
                "resumen", administradorDAO.totalTransferido());
    }
}
