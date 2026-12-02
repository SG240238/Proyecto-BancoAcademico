import java.sql.SQLException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;

@WebServlet("/admin/reportes/total-depositado")
public class ReporteTotalDepositadoServlet
        extends AbstractReporteAdminServlet {

    @Override
    protected String getTituloReporte() {
        return "Total depositado";
    }

    @Override
    protected String getVistaReporte() {
        return "/admin/reporte-total-depositado.jsp";
    }

    @Override
    protected void cargarReporte(HttpServletRequest request)
            throws SQLException {
        request.setAttribute(
                "resumen", administradorDAO.totalDepositado());
    }
}
