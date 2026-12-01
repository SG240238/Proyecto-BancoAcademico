<%@ page contentType="text/html; charset=UTF-8" %>

    <% String usuario=(String) session.getAttribute("usuario"); String rol=(String) session.getAttribute("rol"); if
        (usuario==null || rol==null) { response.sendRedirect("index.jsp"); return; } %>

        <!DOCTYPE html>
        <html lang="es">

        <head>
            <meta charset="UTF-8">
            <title>Banco Académico</title>
        </head>

        <body>

            <h1>Banco Académico</h1>

            <h2>Bienvenido, <%= usuario %>
            </h2>

            <p>Rol: <strong>
                    <%= rol %>
                </strong></p>

            <p>Sesión iniciada correctamente.</p>

        </body>

        </html>