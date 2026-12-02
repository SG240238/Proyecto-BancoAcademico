<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/adminGuard.jspf" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Administración - Banco Académico</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/admin/estilos.css">
</head>
<body>
<header><h1>Banco Académico · Administración</h1></header>
<main>
    <nav class="nav"><a href="<%= request.getContextPath() %>/logout">Cerrar sesión</a></nav>
    <p>Bienvenido, <strong><%= escapeHtml(adminSession.getAttribute("usuario")) %></strong>.</p>
    <h2>Administración</h2>
    <ul class="menu">
        <li><a href="<%= request.getContextPath() %>/admin/clientes">Clientes</a></li>
        <li><a href="<%= request.getContextPath() %>/admin/cuentas">Cuentas</a></li>
    </ul>
    <h2>Reportes</h2>
    <ul class="menu">
        <li><a href="<%= request.getContextPath() %>/admin/reportes/cuentas-activas">Cuentas activas</a></li>
        <li><a href="<%= request.getContextPath() %>/admin/reportes/cuentas-bloqueadas">Cuentas bloqueadas</a></li>
        <li><a href="<%= request.getContextPath() %>/admin/reportes/clientes-registrados">Clientes registrados</a></li>
        <li><a href="<%= request.getContextPath() %>/admin/reportes/historial-transacciones">Historial de transacciones</a></li>
        <li><a href="<%= request.getContextPath() %>/admin/reportes/transacciones-cuenta">Transacciones por cuenta</a></li>
        <li><a href="<%= request.getContextPath() %>/admin/reportes/total-depositado">Total depositado</a></li>
        <li><a href="<%= request.getContextPath() %>/admin/reportes/total-retirado">Total retirado</a></li>
        <li><a href="<%= request.getContextPath() %>/admin/reportes/total-transferido">Total transferido</a></li>
    </ul>
</main>
</body>
</html>
