<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Collections" %>
<%@ include file="/WEB-INF/adminGuard.jspf" %>
<%
    List<?> transacciones =
            (List<?>) request.getAttribute("transacciones");
    if (transacciones == null) {
        transacciones = Collections.emptyList();
    }
    String numeroCuenta = (String) request.getAttribute("numeroCuenta");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Transacciones por cuenta - Banco Académico</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/admin/estilos.css">
</head>
<body>
<header><h1>Transacciones por cuenta</h1></header>
<main>
    <nav class="nav"><a href="<%= request.getContextPath() %>/admin/">Menú administrador</a></nav>
    <form class="panel" action="<%= request.getContextPath() %>/admin/reportes/transacciones-cuenta" method="get">
        <label for="numeroCuenta">Número de cuenta:</label>
        <input id="numeroCuenta" name="numeroCuenta" type="text" maxlength="20" required value="<%= escapeHtml(numeroCuenta) %>">
        <button type="submit">Consultar</button>
    </form>
    <% if (request.getAttribute("error") != null) { %>
        <p class="error"><%= escapeHtml(request.getAttribute("error")) %></p>
    <% } else if (numeroCuenta != null) { %>
        <h2>Cuenta <%= escapeHtml(numeroCuenta) %></h2>
        <table>
            <thead><tr><th>Fecha</th><th>Tipo</th><th>Monto</th><th>Cuenta relacionada</th></tr></thead>
            <tbody>
            <% for (Object transaccion : transacciones) { %>
                <tr><td><%= escapeHtml(beanProperty(transaccion, "Fecha")) %></td><td><%= escapeHtml(beanProperty(transaccion, "Tipo")) %></td><td>$<%= escapeHtml(beanProperty(transaccion, "Monto")) %></td><td><%= escapeHtml(beanProperty(transaccion, "NumeroCuentaRelacionada")) %></td></tr>
            <% } %>
            <% if (transacciones.isEmpty()) { %><tr><td colspan="4">No hay transacciones para esa cuenta.</td></tr><% } %>
            </tbody>
        </table>
    <% } %>
</main>
</body>
</html>
