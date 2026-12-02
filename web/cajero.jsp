<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.*,java.text.*,java.math.*" %>
<%!
    private String h(Object value) {
        if (value == null) return "";
        return String.valueOf(value).replace("&", "&amp;").replace("<", "&lt;")
            .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
    private Object propiedad(Object bean, String nombre)
            throws jakarta.servlet.jsp.JspException {
        if (bean == null) return null;
        try {
            return bean.getClass().getMethod("get" + nombre).invoke(bean);
        } catch (ReflectiveOperationException ex) {
            throw new jakarta.servlet.jsp.JspException(
                "No se pudo leer la propiedad " + nombre + ".", ex);
        }
    }
    private String dinero(Object value) {
        if (value == null) return "0.00";
        return new java.text.DecimalFormat("#,##0.00").format(value instanceof BigDecimal ? ((BigDecimal)value).doubleValue() : ((Number)value).doubleValue());
    }
%>
<%
    if (session.getAttribute("usuario") == null
            || !"CAJERO".equalsIgnoreCase(String.valueOf(session.getAttribute("rol")))) {
        response.sendRedirect(request.getContextPath() + "/index.jsp");
        return;
    }
    String usuario = (String) session.getAttribute("usuario");
    String mensaje = (String) session.getAttribute("mensaje");
    String errorFlash = (String) session.getAttribute("error");
    session.removeAttribute("mensaje"); session.removeAttribute("error");
    String error = (String) request.getAttribute("error");
    List<?> clientes = (List<?>) request.getAttribute("clientes");
    List<?> cuentas = (List<?>) request.getAttribute("cuentas");
    List<?> movimientos = (List<?>) request.getAttribute("movimientos");
    Object cliente = request.getAttribute("clienteSeleccionado");
    Object clienteCuenta = request.getAttribute("clienteCuenta");
    Object cuenta = request.getAttribute("cuentaSeleccionada");
%>
<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Módulo de cajero | Banco Académico</title>
<style>
:root{--navy:#102a43;--blue:#1769aa;--light:#f2f6fb;--ink:#243447;--muted:#64748b;--line:#dce5ef;--green:#16794b;--red:#b42318}
*{box-sizing:border-box}body{margin:0;background:var(--light);font-family:Arial,Helvetica,sans-serif;color:var(--ink)}
header{background:linear-gradient(115deg,#102a43,#1769aa);color:white;padding:22px max(22px,calc((100% - 1120px)/2));display:flex;justify-content:space-between;align-items:center;gap:16px}
header h1{font-size:22px;margin:0 0 5px}header p{margin:0;color:#d9e8f5;font-size:13px}.wrap{max-width:1120px;margin:28px auto;padding:0 18px}
.grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(285px,1fr));gap:18px}.card{background:white;border:1px solid var(--line);border-radius:13px;padding:20px;box-shadow:0 5px 18px #17324d0a;margin-bottom:18px}
h2{font-size:17px;margin:0 0 15px;color:var(--navy)}h3{font-size:15px;margin:18px 0 10px;color:var(--navy)}label{display:block;font-size:13px;font-weight:700;margin:11px 0 6px}
input{width:100%;padding:11px 12px;border:1px solid #cbd5e1;border-radius:8px;font-size:14px;background:white}input:focus{outline:2px solid #bfdbfe;border-color:var(--blue)}
button,.btn{display:inline-block;border:0;border-radius:8px;padding:11px 15px;background:var(--blue);color:white;font-weight:700;text-decoration:none;cursor:pointer;margin-top:12px;font-size:13px}button:hover,.btn:hover{filter:brightness(.93)}.secondary{background:#e8f1fa;color:#164e7a}.danger{background:#a83232}.muted{color:var(--muted);font-size:13px}
.notice{padding:12px 15px;border-radius:9px;margin-bottom:15px;font-size:14px}.success{background:#e8f7ef;color:#146c43}.failure{background:#fff0ef;color:#a1261c}.pill{display:inline-block;border-radius:20px;padding:5px 9px;background:#e8f1fa;color:#164e7a;font-size:11px;font-weight:bold}
table{width:100%;border-collapse:collapse;font-size:13px}th,td{text-align:left;padding:11px 9px;border-bottom:1px solid var(--line)}th{color:#52657a;background:#f8fafc}td{vertical-align:top}.balance{font-size:28px;font-weight:700;color:var(--green);margin:5px 0 12px}.actions{display:flex;flex-wrap:wrap;gap:8px}form.inline{display:inline}footer{text-align:center;color:var(--muted);font-size:12px;padding:25px}
@media(max-width:600px){header{align-items:flex-start;flex-direction:column}.wrap{margin:18px auto}.card{padding:16px}table{display:block;overflow-x:auto;white-space:nowrap}}
</style></head>
<body>
<header><div><h1>Banco Académico</h1><p>Operaciones de caja · Gestión segura de cuentas y movimientos</p></div><div>Sesión: <strong><%=h(usuario)%></strong> &nbsp; <a class="btn secondary" href="inicio.jsp">Menú principal</a> &nbsp; <a class="btn danger" href="<%= request.getContextPath() %>/logout">Cerrar sesión</a></div></header>
<main class="wrap">
<% if (mensaje != null) { %><div class="notice success"><%=h(mensaje)%></div><% } %>
<% if (errorFlash != null) { %><div class="notice failure"><%=h(errorFlash)%></div><% } %>
<% if (error != null) { %><div class="notice failure"><%=h(error)%></div><% } %>
<div class="grid">
<section class="card"><h2>Buscar cliente</h2><form action="cajero" method="get"><input type="hidden" name="accion" value="buscarCliente"><label for="criterio">Código, DUI o nombre completo</label><input id="criterio" name="criterio" maxlength="120" required placeholder="Ej. CLI-001 o nombre"><button type="submit">Buscar cliente</button></form></section>
<section class="card"><h2>Consultar cuenta y saldo</h2><form action="cajero" method="get"><input type="hidden" name="accion" value="consultarCuenta"><label for="numeroCuenta">Número de cuenta</label><input id="numeroCuenta" name="numeroCuenta" maxlength="20" required placeholder="Número de cuenta"><button type="submit">Consultar cuenta</button></form></section>
</div>
<% if (clientes != null) { %><section class="card"><h2>Resultados de clientes</h2><% if(clientes.isEmpty()){ %><p class="muted">No se encontraron clientes con ese criterio.</p><% } else { %><table><thead><tr><th>Código</th><th>Nombre</th><th>DUI</th><th>Estado</th><th>Acción</th></tr></thead><tbody><% for(Object c:clientes){ %><tr><td><%=h(propiedad(c,"CodigoCliente"))%></td><td><%=h(propiedad(c,"NombreCompleto"))%></td><td><%=h(propiedad(c,"Dui"))%></td><td><span class="pill"><%=h(propiedad(c,"Estado"))%></span></td><td><a class="btn secondary" href="cajero?accion=verCuentas&idCliente=<%=h(propiedad(c,"IdCliente"))%>">Ver cuentas</a></td></tr><% } %></tbody></table><% } %></section><% } %>
<% if (cliente != null) { %><section class="card"><h2>Cuentas del cliente</h2><p><strong><%=h(propiedad(cliente,"NombreCompleto"))%></strong> · <%=h(propiedad(cliente,"CodigoCliente"))%> · Estado: <%=h(propiedad(cliente,"Estado"))%></p><% if(cuentas==null || cuentas.isEmpty()){ %><p class="muted">Este cliente no tiene cuentas registradas.</p><% } else { %><table><thead><tr><th>Número</th><th>Saldo</th><th>Estado</th><th></th></tr></thead><tbody><% for(Object c:cuentas){ %><tr><td><%=h(propiedad(c,"NumeroCuenta"))%></td><td>$<%=dinero(propiedad(c,"Saldo"))%></td><td><%=h(propiedad(c,"Estado"))%></td><td><a class="btn secondary" href="cajero?accion=consultarCuenta&numeroCuenta=<%=java.net.URLEncoder.encode(String.valueOf(propiedad(c,"NumeroCuenta")),"UTF-8")%>">Consultar</a></td></tr><% } %></tbody></table><% } %></section><% } %>
<% if (cuenta != null) { %><section class="card"><h2>Detalle de cuenta</h2><div class="grid"><div><p class="muted">Número de cuenta</p><strong><%=h(propiedad(cuenta,"NumeroCuenta"))%></strong><p class="muted">Titular</p><strong><%=h(clienteCuenta==null?"No disponible":propiedad(clienteCuenta,"NombreCompleto"))%></strong><p class="muted">Estado de cuenta</p><span class="pill"><%=h(propiedad(cuenta,"Estado"))%></span></div><div><p class="muted">Saldo disponible</p><div class="balance">$<%=dinero(propiedad(cuenta,"Saldo"))%></div><a class="btn secondary" href="cajero?accion=movimientos&numeroCuenta=<%=java.net.URLEncoder.encode(String.valueOf(propiedad(cuenta,"NumeroCuenta")),"UTF-8")%>">Consultar movimientos</a></div></div></section>
<div class="grid">
<section class="card"><h2>Depósito</h2><form action="cajero" method="post"><input type="hidden" name="accion" value="depositar"><input type="hidden" name="numeroCuenta" value="<%=h(propiedad(cuenta,"NumeroCuenta"))%>"><label>Monto ($)</label><input type="number" name="monto" min="0.01" step="0.01" max="9999999999.99" required placeholder="0.00"><button type="submit">Registrar depósito</button></form></section>
<section class="card"><h2>Retiro</h2><form action="cajero" method="post"><input type="hidden" name="accion" value="retirar"><input type="hidden" name="numeroCuenta" value="<%=h(propiedad(cuenta,"NumeroCuenta"))%>"><label>Monto ($)</label><input type="number" name="monto" min="0.01" step="0.01" max="9999999999.99" required placeholder="0.00"><button class="danger" type="submit">Registrar retiro</button></form></section>
<section class="card"><h2>Transferencia</h2><form action="cajero" method="post"><input type="hidden" name="accion" value="transferir"><label>Cuenta origen</label><input name="cuentaOrigen" value="<%=h(propiedad(cuenta,"NumeroCuenta"))%>" readonly><label>Cuenta destino</label><input name="cuentaDestino" maxlength="20" required placeholder="Número de cuenta destino"><label>Monto ($)</label><input type="number" name="monto" min="0.01" step="0.01" max="9999999999.99" required placeholder="0.00"><button type="submit">Realizar transferencia</button></form></section>
</div><% } %>
<% if (movimientos != null) { %><section class="card"><h2>Historial de movimientos · <%=h(cuenta==null?request.getParameter("numeroCuenta"):propiedad(cuenta,"NumeroCuenta"))%></h2><% if(movimientos.isEmpty()){ %><p class="muted">Esta cuenta todavía no tiene movimientos.</p><% } else { %><table><thead><tr><th>Fecha</th><th>Tipo</th><th>Monto</th><th>Cuenta relacionada</th></tr></thead><tbody><% for(Object m:movimientos){ %><tr><td><%=h(propiedad(m,"Fecha"))%></td><td><%=h(propiedad(m,"Tipo"))%></td><td>$<%=dinero(propiedad(m,"Monto"))%></td><td><%=h(propiedad(m,"CuentaRelacionada")==null?"—":propiedad(m,"CuentaRelacionada"))%></td></tr><% } %></tbody></table><% } %></section><% } %>
</main><footer>Banco Académico · Módulo de cajero</footer></body></html>
