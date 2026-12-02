<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/adminGuard.jspf" %>
<%
    Object cliente = request.getAttribute("cliente");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Información del cliente - Banco Académico</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/admin/estilos.css">
</head>
<body>
<header><h1>Información del cliente</h1></header>
<main>
    <nav class="nav"><a href="<%= request.getContextPath() %>/admin/clientes">Volver a clientes</a><a href="<%= request.getContextPath() %>/admin/">Menú administrador</a></nav>
    <% if (request.getAttribute("error") != null) { %>
        <p class="error"><%= escapeHtml(request.getAttribute("error")) %></p>
    <% } else if (cliente != null) { %>
        <table>
            <tbody>
                <tr><th>ID</th><td><%= escapeHtml(beanProperty(cliente, "IdCliente")) %></td></tr>
                <tr><th>Código</th><td><%= escapeHtml(beanProperty(cliente, "CodigoCliente")) %></td></tr>
                <tr><th>Nombre completo</th><td><%= escapeHtml(beanProperty(cliente, "NombreCompleto")) %></td></tr>
                <tr><th>DUI</th><td><%= escapeHtml(beanProperty(cliente, "Dui")) %></td></tr>
                <tr><th>Teléfono</th><td><%= escapeHtml(beanProperty(cliente, "Telefono")) %></td></tr>
                <tr><th>Correo</th><td><%= escapeHtml(beanProperty(cliente, "CorreoElectronico")) %></td></tr>
                <tr><th>Dirección</th><td><%= escapeHtml(beanProperty(cliente, "Direccion")) %></td></tr>
                <tr><th>Estado</th><td><%= escapeHtml(beanProperty(cliente, "Estado")) %></td></tr>
            </tbody>
        </table>
    <% } %>
</main>
</body>
</html>
