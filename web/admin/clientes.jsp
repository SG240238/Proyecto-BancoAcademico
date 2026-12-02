<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Collections" %>
<%@ include file="/WEB-INF/adminGuard.jspf" %>
<%
    List<?> clientes = (List<?>) request.getAttribute("clientes");
    if (clientes == null) {
        clientes = Collections.emptyList();
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Clientes - Banco Académico</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/admin/estilos.css">
</head>
<body>
<header><h1>Clientes registrados</h1></header>
<main>
    <nav class="nav"><a href="<%= request.getContextPath() %>/admin/">Menú administrador</a></nav>
    <% if (request.getAttribute("error") != null) { %>
        <p class="error"><%= escapeHtml(request.getAttribute("error")) %></p>
    <% } else { %>
        <table>
            <thead><tr><th>Código</th><th>Nombre</th><th>DUI</th><th>Teléfono</th><th>Correo</th><th>Estado</th><th>Detalle</th></tr></thead>
            <tbody>
            <% for (Object cliente : clientes) { %>
                <tr>
                    <td><%= escapeHtml(beanProperty(cliente, "CodigoCliente")) %></td>
                    <td><%= escapeHtml(beanProperty(cliente, "NombreCompleto")) %></td>
                    <td><%= escapeHtml(beanProperty(cliente, "Dui")) %></td>
                    <td><%= escapeHtml(beanProperty(cliente, "Telefono")) %></td>
                    <td><%= escapeHtml(beanProperty(cliente, "CorreoElectronico")) %></td>
                    <td><%= escapeHtml(beanProperty(cliente, "Estado")) %></td>
                    <td><a href="<%= request.getContextPath() %>/admin/cliente?id=<%= escapeHtml(beanProperty(cliente, "IdCliente")) %>">Ver información</a></td>
                </tr>
            <% } %>
            <% if (clientes.isEmpty()) { %>
                <tr><td colspan="7">No hay clientes registrados.</td></tr>
            <% } %>
            </tbody>
        </table>
    <% } %>
</main>
</body>
</html>
