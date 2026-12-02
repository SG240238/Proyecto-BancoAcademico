import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Servlet encargado del cierre de sesión (logout).
 *
 * Requisito Persona 1: "Logout que invalida la sesión".
 * - Mapeado a la URL /logout.
 * - Responde tanto a GET como a POST.
 * - Recupera la sesión con getSession(false) para NO crear una nueva si no
 *   existía, la invalida si está presente y redirige al index.jsp (login).
 */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        // getSession(false): no crear sesión nueva si el usuario no tenía una.
        HttpSession sesion = request.getSession(false);

        if (sesion != null) {
            // Invalida la sesión en el servidor: elimina usuario y rol.
            sesion.invalidate();
        }

        // Vuelve al login (index.jsp) usando la ruta del contexto actual.
        response.sendRedirect(request.getContextPath() + "/index.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        // Un logout por POST (p. ej. un formulario) se trata igual que por GET.
        doGet(request, response);
    }
}
