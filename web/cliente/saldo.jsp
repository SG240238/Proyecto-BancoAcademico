<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,java.util.Collections" %>
<%@ include file="/WEB-INF/clienteGuard.jspf" %>
<%
    List<?> cuentas = (List<?>) request.getAttribute("cuentas");
    if (cuentas == null) {
        cuentas = Collections.emptyList();
    }
    String numeroCuenta = (String) request.getAttribute("numeroCuenta");
    Object cuentaSeleccionada = request.getAttribute("cuenta");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Consultar saldo - Banco Académico</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/admin/estilos.css">
</head>
<body>
<header><h1>Mis saldos</h1></header>
<main>
    <nav class="nav"><a href="<%= request.getContextPath() %>/cliente/index.jsp">Menú de cliente</a></nav>
    <form class="panel" action="<%= request.getContextPath() %>/cliente/saldo" method="get">
        <label for="numeroCuenta">Selecciona una de tus cuentas:</label>
        <select id="numeroCuenta" name="numeroCuenta" required>
            <option value="" disabled <%= numeroCuenta == null ? "selected" : "" %>>Selecciona una cuenta</option>
            <% for (Object cuenta : cuentas) {
                String numero = String.valueOf(
                        clienteBeanProperty(cuenta, "NumeroCuenta"));
            %>
                <option value="<%= clienteEscape(numero) %>" <%= numero.equals(numeroCuenta) ? "selected" : "" %>><%= clienteEscape(numero) %></option>
            <% } %>
        </select>
        <button type="submit">Consultar saldo</button>
    </form>
    <% if (request.getAttribute("error") != null) { %>
        <p class="error"><%= clienteEscape(request.getAttribute("error")) %></p>
    <% } else if (cuentaSeleccionada != null) { %>
        <section class="panel">
            <h2>Cuenta <%= clienteEscape(clienteBeanProperty(cuentaSeleccionada, "NumeroCuenta")) %></h2>
            <p class="total"><%= clienteEscape(clienteMoney(
                    clienteBeanProperty(cuentaSeleccionada, "Saldo"))) %></p>
            <p>Estado: <%= clienteEscape(clienteBeanProperty(cuentaSeleccionada, "Estado")) %></p>
        </section>
    <% } %>
</main>
</body>
</html>
