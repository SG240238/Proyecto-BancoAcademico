import java.sql.SQLException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;

@WebServlet("/admin/reportes/historial-transacciones")
public class ReporteHistorialTransaccionesServlet
        extends AbstractReporteAdminServlet {

    @Override
    protected String getTituloReporte() {
        return "Historial de transacciones";
    }

    @Override
    protected String getVistaReporte() {
        return "/admin/reporte-historial.jsp";
    }

    @Override
    protected void cargarReporte(HttpServletRequest request)
            throws SQLException {
        request.setAttribute(
                "transacciones",
                administradorDAO.listarHistorialTransacciones());
    }
}
