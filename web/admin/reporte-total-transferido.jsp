<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/adminGuard.jspf" %>
<%
    Object resumen = request.getAttribute("resumen");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Total transferido - Banco Académico</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/admin/estilos.css">
</head>
<body>
<header><h1>Total transferido</h1></header>
<main>
    <nav class="nav"><a href="<%= request.getContextPath() %>/admin/">Menú administrador</a></nav>
    <% if (request.getAttribute("error") != null) { %>
        <p class="error"><%= escapeHtml(request.getAttribute("error")) %></p>
    <% } else if (resumen != null) { %>
        <section class="panel">
            <p class="total">$<%= escapeHtml(beanProperty(resumen, "Total")) %></p>
            <p>Transferencias enviadas contabilizadas: <%= escapeHtml(beanProperty(resumen, "CantidadTransacciones")) %></p>
        </section>
    <% } %>
</main>
</body>
</html>
