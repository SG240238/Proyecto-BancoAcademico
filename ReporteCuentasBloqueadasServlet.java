import java.sql.SQLException;
import java.util.List;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;

@WebServlet("/admin/reportes/cuentas-bloqueadas")
public class ReporteCuentasBloqueadasServlet
        extends AbstractReporteAdminServlet {

    @Override
    protected String getTituloReporte() {
        return "Cuentas bloqueadas";
    }

    @Override
    protected String getVistaReporte() {
        return "/admin/reporte-cuentas-bloqueadas.jsp";
    }

    @Override
    protected void cargarReporte(HttpServletRequest request)
            throws SQLException {
        request.setAttribute(
                "cuentas", administradorDAO.listarCuentasBloqueadas());
    }
}
