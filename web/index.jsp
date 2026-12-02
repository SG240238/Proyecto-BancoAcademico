<!DOCTYPE html>
<html lang="es">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Banco Académico</title>
    <style>
        /* ==========================================================================
           Reset mínimo y base de la página
           ========================================================================== */
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        html,
        body {
            height: 100%;
        }

        body {
            display: flex;
            align-items: center;
            justify-content: center;
            min-height: 100vh;
            padding: 24px;
            font-family: system-ui, "Segoe UI", Arial, sans-serif;
            color: #1f2a37;
            background: linear-gradient(135deg, #0f2744 0%, #1d4e89 100%);
        }

        /* ==========================================================================
           Contenedor general: marca (arriba) + tarjeta + pie (abajo)
           ========================================================================== */
        .login-wrap {
            width: 100%;
            max-width: 380px;
            display: flex;
            flex-direction: column;
            align-items: center;
        }

        /* ==========================================================================
           Marca sobre la tarjeta: ícono, título y subtítulo
           ========================================================================== */
        .login-icon {
            display: flex;
            align-items: center;
            justify-content: center;
            width: 60px;
            height: 60px;
            color: #ffffff;
            background: rgba(255, 255, 255, 0.12);
            border: 1px solid rgba(255, 255, 255, 0.28);
            border-radius: 50%;
        }

        .login-icon svg {
            width: 30px;
            height: 30px;
        }

        .login-title {
            margin-top: 16px;
            font-size: 23px;
            font-weight: 600;
            letter-spacing: 0.2px;
            color: #ffffff;
        }

        .login-subtitle {
            margin-top: 6px;
            font-size: 14px;
            color: #c3d2e6;
        }

        /* ==========================================================================
           Tarjeta blanca con el formulario
           ========================================================================== */
        .login-card {
            width: 100%;
            margin-top: 26px;
            padding: 30px 28px;
            background: #ffffff;
            border-radius: 16px;
            box-shadow: 0 22px 48px rgba(6, 20, 40, 0.35);
        }

        /* ==========================================================================
           Campos: etiqueta arriba e input de ancho completo
           ========================================================================== */
        .login-field {
            display: block;
            margin-bottom: 16px;
        }

        .login-field > span {
            display: block;
            margin-bottom: 6px;
            font-size: 13px;
            font-weight: 600;
            color: #33415c;
        }

        .login-field input {
            width: 100%;
            padding: 12px 14px;
            font-size: 15px;
            font-family: inherit;
            color: #1f2a37;
            background: #f8fafc;
            border: 1px solid #d3dae3;
            border-radius: 10px;
            outline: none;
            transition: border-color 0.15s ease, box-shadow 0.15s ease, background 0.15s ease;
        }

        .login-field input::placeholder {
            color: #9aa4b2;
        }

        .login-field input:focus {
            background: #ffffff;
            border-color: #1d4e89;
            box-shadow: 0 0 0 3px rgba(29, 78, 137, 0.15);
        }

        /* ==========================================================================
           Mensaje de error (encima del botón)
           ========================================================================== */
        .login-alert {
            margin-bottom: 16px;
            padding: 11px 14px;
            font-size: 13.5px;
            color: #a11a1a;
            background: #fdecec;
            border: 1px solid #f6cccc;
            border-radius: 10px;
        }

        /* ==========================================================================
           Botón principal
           ========================================================================== */
        .login-btn {
            width: 100%;
            padding: 13px 16px;
            font-size: 15px;
            font-weight: 600;
            font-family: inherit;
            color: #ffffff;
            background: #1d4e89;
            border: none;
            border-radius: 10px;
            cursor: pointer;
            transition: background 0.2s ease, box-shadow 0.2s ease, transform 0.1s ease;
        }

        .login-btn:hover {
            background: #163a68;
            box-shadow: 0 8px 18px rgba(22, 58, 104, 0.35);
        }

        .login-btn:active {
            transform: translateY(1px);
        }

        .login-btn:focus-visible {
            outline: none;
            box-shadow: 0 0 0 3px rgba(29, 78, 137, 0.25);
        }

        /* ==========================================================================
           Pie de página bajo la tarjeta
           ========================================================================== */
        .login-footer {
            margin-top: 18px;
            font-size: 12.5px;
            text-align: center;
            color: #a9bed8;
        }

        /* ==========================================================================
           Ajustes para pantallas pequeñas
           ========================================================================== */
        @media (max-width: 420px) {
            body {
                padding: 16px;
            }

            .login-card {
                padding: 24px 20px;
            }

            .login-title {
                font-size: 21px;
            }
        }
    </style>
</head>

<body>

    <main class="login-wrap">

        <!-- Marca: ícono de banco, título y subtítulo -->
        <div class="login-icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"
                 stroke-linecap="round" stroke-linejoin="round">
                <path d="M3 9.5 12 4l9 5.5" />
                <path d="M5 10v8" />
                <path d="M9.5 10v8" />
                <path d="M14.5 10v8" />
                <path d="M19 10v8" />
                <path d="M3 20h18" />
            </svg>
        </div>
        <h1 class="login-title">Banco Académico</h1>
        <p class="login-subtitle">Accede a tu cuenta</p>

        <!-- Tarjeta con el formulario -->
        <section class="login-card">
            <form action="login" method="post">

                <label class="login-field">
                    <span>Usuario:</span>
                    <input type="text" name="usuario" placeholder="Escribe tu usuario" required>
                </label>

                <label class="login-field">
                    <span>Contraseña:</span>
                    <input type="password" name="password" placeholder="Escribe tu contraseña" required>
                </label>

                <% if (request.getParameter("error") !=null) { %>
                    <p class="login-alert">Usuario o contraseña incorrectos</p>
                    <% } %>

                        <button type="submit" class="login-btn">Iniciar sesión</button>

            </form>
        </section>

        <!-- Pie de página -->
        <p class="login-footer">Proyecto académico · Fase 3</p>

    </main>

</body>

</html>
