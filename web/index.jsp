<!DOCTYPE html>
<html lang="es">

<head>
    <meta charset="UTF-8">
    <title>Banco Académico</title>
</head>

<body>

    <h2>Banco Académico</h2>

    <% if (request.getParameter("error") !=null) { %>
        <p style="color:red;">Usuario o contraseña incorrectos</p>
        <% } %>

            <form action="login" method="post">

                <label>Usuario:</label>
                <input type="text" name="usuario" required>

                <br><br>

                <label>Contraseña:</label>
                <input type="password" name="password" required>

                <br><br>

                <button type="submit">Iniciar sesión</button>

            </form>

</body>

</html>