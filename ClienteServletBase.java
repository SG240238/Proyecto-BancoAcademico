import java.io.IOException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public abstract class ClienteServletBase extends HttpServlet {

    protected String obtenerUsuarioCliente(HttpServletRequest request,
            HttpServletResponse response) throws IOException {
        HttpSession sesion = request.getSession(false);
        if (sesion == null
                || sesion.getAttribute("usuario") == null
                || !"CLIENTE".equalsIgnoreCase(
                        String.valueOf(sesion.getAttribute("rol")))) {
            response.sendRedirect(
                    request.getContextPath() + "/index.jsp");
            return null;
        }

        return String.valueOf(sesion.getAttribute("usuario"));
    }

    protected void registrarError(HttpServletRequest request,
            HttpServletResponse response, String mensaje) {
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        request.setAttribute("error", mensaje);
    }
}
