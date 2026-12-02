<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Collections" %>
<%@ include file="/WEB-INF/adminGuard.jspf" %>
<%
    List<?> cuentas = (List<?>) request.getAttribute("cuentas");
    if (cuentas == null) {
        cuentas = Collections.emptyList();
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Cuentas - Banco Académico</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/admin/estilos.css">
</head>
<body>
<header><h1>Cuentas</h1></header>
<main>
    <nav class="nav"><a href="<%= request.getContextPath() %>/admin/">Menú administrador</a></nav>
    <% if (request.getAttribute("error") != null) { %>
        <p class="error"><%= escapeHtml(request.getAttribute("error")) %></p>
    <% } else { %>
        <table>
            <thead><tr><th>Número de cuenta</th><th>Cliente</th><th>Saldo</th><th>Estado</th></tr></thead>
            <tbody>
            <% for (Object cuenta : cuentas) { %>
                <tr>
                    <td><%= escapeHtml(beanProperty(cuenta, "NumeroCuenta")) %></td>
                    <td><%= escapeHtml(beanProperty(cuenta, "NombreCliente")) %></td>
                    <td>$<%= escapeHtml(beanProperty(cuenta, "Saldo")) %></td>
                    <td><%= escapeHtml(beanProperty(cuenta, "Estado")) %></td>
                </tr>
            <% } %>
            <% if (cuentas.isEmpty()) { %>
                <tr><td colspan="4">No hay cuentas registradas.</td></tr>
            <% } %>
            </tbody>
        </table>
    <% } %>
</main>
</body>
</html>
