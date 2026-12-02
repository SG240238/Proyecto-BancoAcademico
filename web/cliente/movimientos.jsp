<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,java.util.Collections" %>
<%@ include file="/WEB-INF/clienteGuard.jspf" %>
<%
    List<?> cuentas = (List<?>) request.getAttribute("cuentas");
    if (cuentas == null) {
        cuentas = Collections.emptyList();
    }
    List<?> movimientos = (List<?>) request.getAttribute("movimientos");
    if (movimientos == null) {
        movimientos = Collections.emptyList();
    }
    String numeroCuenta = (String) request.getAttribute("numeroCuenta");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Mis movimientos - Banco Académico</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/admin/estilos.css">
</head>
<body>
<header><h1>Mis movimientos</h1></header>
<main>
    <nav class="nav"><a href="<%= request.getContextPath() %>/cliente/index.jsp">Menú de cliente</a></nav>
    <form class="panel" action="<%= request.getContextPath() %>/cliente/movimientos" method="get">
        <label for="numeroCuenta">Selecciona una de tus cuentas:</label>
        <select id="numeroCuenta" name="numeroCuenta" required>
            <option value="" disabled <%= numeroCuenta == null ? "selected" : "" %>>Selecciona una cuenta</option>
            <% for (Object cuenta : cuentas) {
                String numero = String.valueOf(
                        clienteBeanProperty(cuenta, "NumeroCuenta"));
            %>
                <option value="<%= clienteEscape(numero) %>" <%= numero.equals(numeroCuenta) ? "selected" : "" %>><%= clienteEscape(numero) %></option>
            <% } %>
        </select>
        <button type="submit">Consultar movimientos</button>
    </form>
    <% if (request.getAttribute("error") != null) { %>
        <p class="error"><%= clienteEscape(request.getAttribute("error")) %></p>
    <% } else if (numeroCuenta != null) { %>
        <h2>Cuenta <%= clienteEscape(numeroCuenta) %></h2>
        <table>
            <thead><tr><th>Fecha</th><th>Tipo</th><th>Monto</th><th>Cuenta relacionada</th></tr></thead>
            <tbody>
            <% for (Object movimiento : movimientos) { %>
                <tr>
                    <td><%= clienteEscape(clienteBeanProperty(movimiento, "Fecha")) %></td>
                    <td><%= clienteEscape(clienteBeanProperty(movimiento, "Tipo")) %></td>
                    <td><%= clienteEscape(clienteMoney(clienteBeanProperty(movimiento, "Monto"))) %></td>
                    <td><%= clienteEscape(clienteBeanProperty(movimiento, "NumeroCuentaRelacionada")) %></td>
                </tr>
            <% } %>
            <% if (movimientos.isEmpty()) { %>
                <tr><td colspan="4">No hay movimientos para esa cuenta.</td></tr>
            <% } %>
            </tbody>
        </table>
    <% } %>
</main>
</body>
</html>
