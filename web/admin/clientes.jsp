<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Collections" %>
<%@ include file="/WEB-INF/adminGuard.jspf" %>
<%
    List<?> clientes = (List<?>) request.getAttribute("clientes");
    if (clientes == null) {
        clientes = Collections.emptyList();
    }

    String[] estados = { "Activo", "Inactivo", "Bloqueado" };
    String estadoSeleccionado = request.getParameter("estado");
    if (estadoSeleccionado == null || estadoSeleccionado.isEmpty()) {
        estadoSeleccionado = "Activo";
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

    <% if (request.getAttribute("mensaje") != null) { %>
        <p class="exito"><%= escapeHtml(request.getAttribute("mensaje")) %></p>
    <% } %>
    <% if (request.getAttribute("error") != null) { %>
        <p class="error"><%= escapeHtml(request.getAttribute("error")) %></p>
    <% } %>

    <section class="panel">
        <h2>Registrar nuevo cliente</h2>
        <form class="formulario-cliente" action="<%= request.getContextPath() %>/admin/clientes" method="post">
            <label>Código
                <input type="text" name="codigoCliente" maxlength="20" required
                       value="<%= escapeHtml(request.getParameter("codigoCliente")) %>">
            </label>
            <label>DUI
                <input type="text" name="dui" maxlength="10" required placeholder="00000000-0"
                       value="<%= escapeHtml(request.getParameter("dui")) %>">
            </label>
            <label>Nombre completo
                <input type="text" name="nombreCompleto" maxlength="120" required
                       value="<%= escapeHtml(request.getParameter("nombreCompleto")) %>">
            </label>
            <label>Teléfono
                <input type="text" name="telefono" maxlength="9" placeholder="76543210"
                       value="<%= escapeHtml(request.getParameter("telefono")) %>">
            </label>
            <label>Correo electrónico
                <input type="email" name="correoElectronico" maxlength="100"
                       value="<%= escapeHtml(request.getParameter("correoElectronico")) %>">
            </label>
            <label>Dirección
                <input type="text" name="direccion" maxlength="255" required
                       value="<%= escapeHtml(request.getParameter("direccion")) %>">
            </label>
            <label>Estado
                <select name="estado">
                    <% for (String estado : estados) { %>
                        <option value="<%= estado %>" <%= estado.equals(estadoSeleccionado) ? "selected" : "" %>><%= estado %></option>
                    <% } %>
                </select>
            </label>
            <button type="submit">Registrar cliente</button>
        </form>
    </section>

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
</main>
</body>
</html>
