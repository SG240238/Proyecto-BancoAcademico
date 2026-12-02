<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/clienteGuard.jspf" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Área de cliente - Banco Académico</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/admin/estilos.css">
</head>
<body>
<header><h1>Banco Académico · Área de cliente</h1></header>
<main>
    <nav class="nav"><a href="<%= request.getContextPath() %>/logout">Cerrar sesión</a></nav>
    <p>Bienvenido, <strong><%= clienteEscape(clienteSesion.getAttribute("usuario")) %></strong>.</p>
    <h2>Mis servicios</h2>
    <ul class="menu">
        <li><a href="<%= request.getContextPath() %>/cliente/cuentas">Mis cuentas</a></li>
        <li><a href="<%= request.getContextPath() %>/cliente/saldo">Mis saldos</a></li>
        <li><a href="<%= request.getContextPath() %>/cliente/movimientos">Mis movimientos</a></li>
        <li><a href="<%= request.getContextPath() %>/cliente/operaciones">Operaciones</a></li>
    </ul>
</main>
</body>
</html>
