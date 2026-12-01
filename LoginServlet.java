import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String usuario = request.getParameter("usuario");
        String password = request.getParameter("password");

        System.out.println("==============================");
        System.out.println("USUARIO RECIBIDO: " + usuario);
        System.out.println("PASSWORD RECIBIDO: " + password);

        UsuarioDAO usuarioDAO = new UsuarioDAO();

        Usuario usuarioEncontrado = usuarioDAO.autenticar(usuario, password);

        if (usuarioEncontrado != null) {

            System.out.println("LOGIN EXITOSO");
            System.out.println("Usuario: " +
                    usuarioEncontrado.getUsuario());
            System.out.println("Rol: " +
                    usuarioEncontrado.getRol());

            HttpSession session = request.getSession();

            session.setAttribute("usuario",
                    usuarioEncontrado.getUsuario());

            session.setAttribute("rol",
                    usuarioEncontrado.getRol());

            // Redirige a la página de inicio después del login
            response.sendRedirect("inicio.jsp");

        } else {

            System.out.println("LOGIN FALLIDO");

            response.sendRedirect("index.jsp?error=1");
        }
    }
}