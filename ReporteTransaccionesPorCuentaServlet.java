import java.sql.SQLException;
import java.util.Collections;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;

@WebServlet("/admin/reportes/transacciones-cuenta")
public class ReporteTransaccionesPorCuentaServlet
        extends AbstractReporteAdminServlet {

    @Override
    protected String getTituloReporte() {
        return "Transacciones por cuenta";
    }

    @Override
    protected String getVistaReporte() {
        return "/admin/reporte-cuenta.jsp";
    }

    @Override
    protected void cargarReporte(HttpServletRequest request)
            throws SQLException {
        String numeroCuenta = request.getParameter("numeroCuenta");
        request.setAttribute("numeroCuenta", numeroCuenta);
        if (numeroCuenta == null) {
            request.setAttribute("transacciones", Collections.emptyList());
            return;
        }

        request.setAttribute(
                "transacciones",
                administradorDAO.listarTransaccionesPorCuenta(numeroCuenta));
    }
}
