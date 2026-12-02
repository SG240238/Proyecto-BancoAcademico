import java.sql.SQLException;
import java.util.List;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;

@WebServlet("/admin/reportes/cuentas-activas")
public class ReporteCuentasActivasServlet
        extends AbstractReporteAdminServlet {

    @Override
    protected String getTituloReporte() {
        return "Cuentas activas";
    }

    @Override
    protected String getVistaReporte() {
        return "/admin/reporte-cuentas-activas.jsp";
    }

    @Override
    protected void cargarReporte(HttpServletRequest request)
            throws SQLException {
        List<CuentaReporte> cuentas =
                administradorDAO.listarCuentasActivas();
        request.setAttribute("cuentas", cuentas);
    }
}
