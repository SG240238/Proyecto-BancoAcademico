import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Controlador web del módulo de cajero. */
@WebServlet("/cajero")
public class CajeroServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CajeroDAO dao = new CajeroDAO();

    private boolean validarSesion(HttpServletRequest request, HttpServletResponse response) throws IOException {
        jakarta.servlet.http.HttpSession sesion = request.getSession(false);
        if (sesion == null
                || sesion.getAttribute("usuario") == null
                || !"CAJERO".equalsIgnoreCase(
                        String.valueOf(sesion.getAttribute("rol")))) {
            response.sendRedirect(
                    request.getContextPath() + "/index.jsp?error=sesion");
            return false;
        }
        return true;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!validarSesion(request, response)) return;
        request.setCharacterEncoding("UTF-8");
        try {
            String accion = request.getParameter("accion");
            if ("buscarCliente".equals(accion)) {
                String criterio = request.getParameter("criterio");
                if (criterio == null || criterio.trim().isEmpty()) throw new IllegalArgumentException("Escribe un código, DUI o nombre para buscar.");
                request.setAttribute("clientes", dao.buscarClientes(criterio));
            } else if ("verCuentas".equals(accion)) {
                int id = Integer.parseInt(request.getParameter("idCliente"));
                request.setAttribute("clienteSeleccionado", dao.buscarClientePorId(id));
                request.setAttribute("cuentas", dao.listarCuentasCliente(id));
            } else if ("consultarCuenta".equals(accion) || "movimientos".equals(accion)) {
                String numero = request.getParameter("numeroCuenta");
                Cuenta cuenta = dao.buscarCuenta(numero);
                if (cuenta == null) throw new IllegalArgumentException("No se encontró la cuenta indicada.");
                request.setAttribute("cuentaSeleccionada", cuenta);
                request.setAttribute("clienteCuenta", dao.buscarClientePorId(cuenta.getIdCliente()));
                if ("movimientos".equals(accion)) request.setAttribute("movimientos", dao.consultarMovimientos(numero));
            }
        } catch (NumberFormatException ex) {
            request.setAttribute("error", "El identificador proporcionado no es válido.");
        } catch (IllegalArgumentException ex) {
            request.setAttribute("error", ex.getMessage());
        } catch (SQLException ex) {
            log("Error consultando información del cajero", ex);
            request.setAttribute("error", "No fue posible consultar la información. Verifica la conexión con MySQL.");
        }
        request.getRequestDispatcher("/cajero.jsp").forward(request, response);
    }

    private BigDecimal leerMonto(HttpServletRequest request) {
        String valor = request.getParameter("monto");
        if (valor == null || valor.trim().isEmpty())
            throw new IllegalArgumentException("Debes ingresar el monto de la operación.");
        try {
            return new BigDecimal(valor.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El monto ingresado no tiene un formato válido.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!validarSesion(request, response)) return;
        request.setCharacterEncoding("UTF-8");
        String accion = request.getParameter("accion");
        try {
            if ("depositar".equals(accion)) {
                dao.depositar(request.getParameter("numeroCuenta"), leerMonto(request));
                request.getSession().setAttribute("mensaje", "Depósito realizado y registrado correctamente.");
            } else if ("retirar".equals(accion)) {
                dao.retirar(request.getParameter("numeroCuenta"), leerMonto(request));
                request.getSession().setAttribute("mensaje", "Retiro realizado y registrado correctamente.");
            } else if ("transferir".equals(accion)) {
                dao.transferir(request.getParameter("cuentaOrigen"), request.getParameter("cuentaDestino"), leerMonto(request));
                request.getSession().setAttribute("mensaje", "Transferencia realizada y ambas transacciones fueron registradas.");
            } else {
                throw new IllegalArgumentException("La operación solicitada no es válida.");
            }
        } catch (NumberFormatException ex) {
            request.getSession().setAttribute("error", "Ingresa un monto numérico válido.");
        } catch (IllegalArgumentException ex) {
            request.getSession().setAttribute("error", ex.getMessage());
        } catch (SQLException ex) {
            log("Error ejecutando operación bancaria", ex);
            request.getSession().setAttribute("error", "No se pudo completar la operación. No se aplicaron cambios parciales.");
        }
        String cuenta = request.getParameter("numeroCuenta");
        if (cuenta == null || cuenta.trim().isEmpty()) cuenta = request.getParameter("cuentaOrigen");
        response.sendRedirect(request.getContextPath() + "/cajero"
                + (cuenta == null ? "" : "?accion=consultarCuenta&numeroCuenta="
                        + java.net.URLEncoder.encode(cuenta,
                                java.nio.charset.StandardCharsets.UTF_8)));
    }
}
