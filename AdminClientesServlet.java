import java.io.IOException;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/clientes")
public class AdminClientesServlet extends HttpServlet {

    private static final String VISTA = "/admin/clientes.jsp";

    private final AdministradorDAO administradorDAO =
            new AdministradorDAO();

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        cargarClientes(request);
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {
        String codigo = limpiar(request.getParameter("codigoCliente"));
        String dui = limpiar(request.getParameter("dui"));
        String nombre = limpiar(request.getParameter("nombreCompleto"));
        String telefono = limpiar(request.getParameter("telefono"))
                .replace("-", "");
        String correo = limpiar(request.getParameter("correoElectronico"));
        String direccion = limpiar(request.getParameter("direccion"));
        String estado = limpiar(request.getParameter("estado"));

        String error = validar(codigo, dui, nombre, telefono, direccion);
        if (error != null) {
            request.setAttribute("error", error);
            cargarClientes(request);
            request.getRequestDispatcher(VISTA).forward(request, response);
            return;
        }

        Cliente cliente = new Cliente();
        cliente.setCodigoCliente(codigo);
        cliente.setDui(dui);
        cliente.setNombreCompleto(nombre);
        cliente.setTelefono(telefono);
        cliente.setCorreoElectronico(correo.isEmpty() ? null : correo);
        cliente.setDireccion(direccion);
        cliente.setEstado(estado.isEmpty() ? "Activo" : estado);

        try {
            int idCliente = administradorDAO.insertarCliente(cliente);
            request.setAttribute("mensaje",
                    "Cliente \"" + nombre + "\" registrado con el ID "
                            + idCliente + ".");
        } catch (SQLException e) {
            getServletContext().log("Error al registrar cliente.", e);
            request.setAttribute("error", mensajeError(e));
        }

        cargarClientes(request);
        request.getRequestDispatcher(VISTA).forward(request, response);
    }

    private void cargarClientes(HttpServletRequest request) {
        try {
            request.setAttribute(
                    "clientes", administradorDAO.listarClientes());
        } catch (SQLException e) {
            getServletContext().log("Error al listar clientes.", e);
            request.setAttribute(
                    "error", "No se pudieron cargar los clientes.");
        }
    }

    private String validar(String codigo, String dui, String nombre,
            String telefono, String direccion) {
        if (codigo.isEmpty()) {
            return "El código del cliente es obligatorio.";
        }

        if (dui.isEmpty()) {
            return "El DUI es obligatorio.";
        }

        if (!dui.matches("\\d{8}-\\d")) {
            return "El DUI debe tener el formato 00000000-0.";
        }

        if (nombre.isEmpty()) {
            return "El nombre completo es obligatorio.";
        }

        if (direccion.isEmpty()) {
            return "La dirección es obligatoria.";
        }

        if (!telefono.isEmpty() && !telefono.matches("\\d{8}")) {
            return "El teléfono debe tener 8 dígitos. Ejemplo: 76543210.";
        }

        return null;
    }

    private String mensajeError(SQLException e) {
        if (e.getErrorCode() == 1062) {
            String mensaje = e.getMessage();

            if (mensaje != null && mensaje.contains("codigo_cliente")) {
                return "El código del cliente ya está registrado.";
            }

            if (mensaje != null && mensaje.contains("dui")) {
                return "El DUI ya está registrado.";
            }

            if (mensaje != null && mensaje.contains("correo_electronico")) {
                return "El correo ya está registrado.";
            }

            return "El código, DUI o correo ya están registrados.";
        }

        return "No se pudo registrar el cliente. Verifique los datos.";
    }

    private String limpiar(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
