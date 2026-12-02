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
    <title>Operaciones - Banco Académico</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/admin/estilos.css">
</head>
<body>
<header><h1>Operaciones de cliente</h1></header>
<main>
    <nav class="nav"><a href="<%= request.getContextPath() %>/cliente/index.jsp">Menú de cliente</a></nav>
    <% if (request.getAttribute("mensaje") != null) { %>
        <p class="panel"><%= clienteEscape(request.getAttribute("mensaje")) %></p>
    <% } %>
    <% if (request.getAttribute("error") != null) { %>
        <p class="error"><%= clienteEscape(request.getAttribute("error")) %></p>
    <% } %>

    <div class="menu">
        <section class="panel">
            <h2>Depósito</h2>
            <form action="<%= request.getContextPath() %>/cliente/operaciones" method="post">
                <input type="hidden" name="accion" value="depositar">
                <label for="cuentaDeposito">Cuenta propia:</label>
                <select id="cuentaDeposito" name="numeroCuenta" required>
                    <% for (Object cuenta : cuentas) {
                        String numero = String.valueOf(
                                clienteBeanProperty(cuenta, "NumeroCuenta"));
                    %>
                        <option value="<%= clienteEscape(numero) %>"><%= clienteEscape(numero) %></option>
                    <% } %>
                </select>
                <label for="montoDeposito">Monto:</label>
                <input id="montoDeposito" type="number" name="monto" min="0.01" step="0.01" required>
                <button type="submit">Depositar</button>
            </form>
        </section>

        <section class="panel">
            <h2>Retiro</h2>
            <form action="<%= request.getContextPath() %>/cliente/operaciones" method="post">
                <input type="hidden" name="accion" value="retirar">
                <label for="cuentaRetiro">Cuenta propia:</label>
                <select id="cuentaRetiro" name="numeroCuenta" required>
                    <% for (Object cuenta : cuentas) {
                        String numero = String.valueOf(
                                clienteBeanProperty(cuenta, "NumeroCuenta"));
                    %>
                        <option value="<%= clienteEscape(numero) %>"><%= clienteEscape(numero) %></option>
                    <% } %>
                </select>
                <label for="montoRetiro">Monto:</label>
                <input id="montoRetiro" type="number" name="monto" min="0.01" step="0.01" required>
                <button type="submit">Retirar</button>
            </form>
        </section>

        <section class="panel">
            <h2>Transferencia</h2>
            <form action="<%= request.getContextPath() %>/cliente/operaciones" method="post">
                <input type="hidden" name="accion" value="transferir">
                <label for="cuentaOrigen">Cuenta origen propia:</label>
                <select id="cuentaOrigen" name="numeroOrigen" required>
                    <% for (Object cuenta : cuentas) {
                        String numero = String.valueOf(
                                clienteBeanProperty(cuenta, "NumeroCuenta"));
                    %>
                        <option value="<%= clienteEscape(numero) %>"><%= clienteEscape(numero) %></option>
                    <% } %>
                </select>
                <label for="numeroDestino">Cuenta destino:</label>
                <input id="numeroDestino" name="numeroDestino" maxlength="20" required>
                <label for="montoTransferencia">Monto:</label>
                <input id="montoTransferencia" type="number" name="monto" min="0.01" step="0.01" required>
                <button type="submit">Transferir</button>
            </form>
        </section>
    </div>
</main>
</body>
</html>
