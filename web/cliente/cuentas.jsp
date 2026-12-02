<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,java.util.Collections" %>
<%@ include file="/WEB-INF/clienteGuard.jspf" %>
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
    <title>Mis cuentas - Banco Académico</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/admin/estilos.css">
</head>
<body>
<header><h1>Mis cuentas</h1></header>
<main>
    <nav class="nav"><a href="<%= request.getContextPath() %>/cliente/index.jsp">Menú de cliente</a></nav>
    <% if (request.getAttribute("error") != null) { %>
        <p class="error"><%= clienteEscape(request.getAttribute("error")) %></p>
    <% } else { %>
        <table>
            <thead><tr><th>Número de cuenta</th><th>Saldo</th><th>Estado</th></tr></thead>
            <tbody>
            <% for (Object cuenta : cuentas) { %>
                <tr>
                    <td><%= clienteEscape(clienteBeanProperty(cuenta, "NumeroCuenta")) %></td>
                    <td><%= clienteEscape(clienteMoney(clienteBeanProperty(cuenta, "Saldo"))) %></td>
                    <td><%= clienteEscape(clienteBeanProperty(cuenta, "Estado")) %></td>
                </tr>
            <% } %>
            <% if (cuentas.isEmpty()) { %>
                <tr><td colspan="3">No tienes cuentas registradas.</td></tr>
            <% } %>
            </tbody>
        </table>
    <% } %>
</main>
</body>
</html>
