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

@WebFilter({ "/admin/*", "/inicio.jsp" })
public class AdminFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
            FilterChain chain) throws IOException, ServletException {
        HttpServletRequest solicitud = (HttpServletRequest) request;
        HttpServletResponse respuesta = (HttpServletResponse) response;
        HttpSession sesion = solicitud.getSession(false);
        boolean esAdministrador = sesion != null
                && sesion.getAttribute("usuario") != null
                && "ADMINISTRADOR".equalsIgnoreCase(
                        String.valueOf(sesion.getAttribute("rol")));

        if ("/inicio.jsp".equals(solicitud.getServletPath())) {
            if (esAdministrador) {
                respuesta.sendRedirect(
                        solicitud.getContextPath() + "/admin/index.jsp");
                return;
            }

            chain.doFilter(request, response);
            return;
        }

        if (!esAdministrador) {
            respuesta.sendRedirect(
                    solicitud.getContextPath() + "/index.jsp");
            return;
        }

        chain.doFilter(request, response);
    }
}
