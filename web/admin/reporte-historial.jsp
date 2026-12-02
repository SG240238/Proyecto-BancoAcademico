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
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Historial de transacciones - Banco Académico</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/admin/estilos.css">
</head>
<body>
<header><h1>Historial de transacciones</h1></header>
<main>
    <nav class="nav"><a href="<%= request.getContextPath() %>/admin/">Menú administrador</a></nav>
    <% if (request.getAttribute("error") != null) { %>
        <p class="error"><%= escapeHtml(request.getAttribute("error")) %></p>
    <% } else { %>
        <table>
            <thead><tr><th>Fecha</th><th>Cuenta</th><th>Tipo</th><th>Monto</th><th>Cuenta relacionada</th></tr></thead>
            <tbody>
            <% for (Object transaccion : transacciones) { %>
                <tr><td><%= escapeHtml(beanProperty(transaccion, "Fecha")) %></td><td><%= escapeHtml(beanProperty(transaccion, "NumeroCuenta")) %></td><td><%= escapeHtml(beanProperty(transaccion, "Tipo")) %></td><td>$<%= escapeHtml(beanProperty(transaccion, "Monto")) %></td><td><%= escapeHtml(beanProperty(transaccion, "NumeroCuentaRelacionada")) %></td></tr>
            <% } %>
            <% if (transacciones.isEmpty()) { %><tr><td colspan="5">No hay transacciones registradas.</td></tr><% } %>
            </tbody>
        </table>
    <% } %>
</main>
</body>
</html>
