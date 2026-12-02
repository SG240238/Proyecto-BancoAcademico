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

@WebFilter({ "/cliente/*", "/cajero", "/cajero/*", "/cajero.jsp",
        "/inicio.jsp" })
public class ClienteFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
            FilterChain chain) throws IOException, ServletException {
        HttpServletRequest solicitud = (HttpServletRequest) request;
        HttpServletResponse respuesta = (HttpServletResponse) response;
        String servletPath = solicitud.getServletPath();

        if ("/inicio.jsp".equals(servletPath)) {
            HttpSession sesion = solicitud.getSession(false);
            if (sesion != null
                    && sesion.getAttribute("usuario") != null
                    && "CLIENTE".equalsIgnoreCase(
                            String.valueOf(sesion.getAttribute("rol")))) {
                respuesta.sendRedirect(
                        solicitud.getContextPath() + "/cliente/index.jsp");
                return;
            }

            chain.doFilter(request, response);
            return;
        }

        if (esRutaCliente(servletPath)) {
            HttpSession sesion = solicitud.getSession(false);
            if (sesion == null
                    || sesion.getAttribute("usuario") == null
                    || !"CLIENTE".equalsIgnoreCase(
                            String.valueOf(sesion.getAttribute("rol")))) {
                respuesta.sendRedirect(
                        solicitud.getContextPath() + "/index.jsp");
                return;
            }
        } else if (esRutaCajero(servletPath)) {
            HttpSession sesion = solicitud.getSession(false);
            if (sesion != null
                    && "CLIENTE".equalsIgnoreCase(
                            String.valueOf(sesion.getAttribute("rol")))) {
                respuesta.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        }

        chain.doFilter(request, response);
    }

    private boolean esRutaCliente(String servletPath) {
        return servletPath != null
                && (servletPath.equals("/cliente")
                        || servletPath.startsWith("/cliente/"));
    }

    private boolean esRutaCajero(String servletPath) {
        return "/cajero".equals(servletPath)
                || "/cajero.jsp".equals(servletPath)
                || (servletPath != null
                        && servletPath.startsWith("/cajero/"));
    }
}
