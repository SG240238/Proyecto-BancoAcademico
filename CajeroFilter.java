import java.io.IOException;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter({ "/cajero", "/cajero/*", "/cajero.jsp", "/inicio.jsp" })
public class CajeroFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
            FilterChain chain) throws IOException, ServletException {
        HttpServletRequest solicitud = (HttpServletRequest) request;
        HttpServletResponse respuesta = (HttpServletResponse) response;
        HttpSession sesion = solicitud.getSession(false);
        String servletPath = solicitud.getServletPath();

        if ("/inicio.jsp".equals(servletPath)) {
            if (esCajero(sesion)) {
                respuesta.sendRedirect(
                        solicitud.getContextPath() + "/cajero");
                return;
            }

            chain.doFilter(request, response);
            return;
        }

        if (!esCajero(sesion)) {
            respuesta.sendRedirect(
                    solicitud.getContextPath() + "/index.jsp");
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean esCajero(HttpSession sesion) {
        return sesion != null
                && sesion.getAttribute("usuario") != null
                && "CAJERO".equalsIgnoreCase(
                        String.valueOf(sesion.getAttribute("rol")));
    }
}
