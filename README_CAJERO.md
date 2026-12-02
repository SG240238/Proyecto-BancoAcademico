# Banco Académico — Módulo de cajero (Persona 3)

Este módulo corresponde únicamente a las responsabilidades indicadas para Persona 3: búsqueda de clientes y cuentas, consulta de saldo y movimientos, depósitos, retiros y transferencias.

## Arquitectura

`JSP → CajeroServlet → JavaBeans (Cliente, Cuenta, Movimiento) → CajeroDAO → JDBC → MySQL`

- `web/cajero.jsp`: interfaz del cajero.
- `CajeroServlet.java`: recibe consultas y operaciones en `/cajero`, valida la sesión y presenta mensajes.
- `CajeroFilter.java`: protege `/cajero` y el acceso directo a `cajero.jsp`, exigiendo el rol `CAJERO`.
- `CajeroDAO.java`: consultas SQL y operaciones monetarias con transacciones JDBC.
- `Movimiento.java`: JavaBean para el historial.
- `Cuenta.java` y `Cliente.java`: modelos existentes reutilizados.

## Reglas implementadas

- No permite depositar ni retirar en cuentas que no estén en estado `ACTIVA`.
- No permite retirar cuando el cliente titular está inactivo.
- No permite retirar más que el saldo disponible.
- Los montos deben ser positivos y tener como máximo dos decimales.
- Los depósitos, retiros y transferencias actualizan saldo y registran su transacción dentro de una misma transacción SQL; si falla un paso, se ejecuta rollback.
- Las transferencias requieren dos cuentas distintas y activas; se registra el envío y la recepción.
- El Servlet y la JSP vuelven a verificar el rol `CAJERO` como defensa adicional al filtro.
- El historial muestra los movimientos más recientes (hasta 100) y la cuenta relacionada cuando aplica.

## Requisitos para ejecutar

- JDK 21.
- Apache Tomcat 10.1 o compatible con Jakarta Servlet 6.
- MySQL 8.x.
- Base de datos `banco_academico_db` creada con `Banco_Academico_Fase1 (1).sql`.

Configura las credenciales mediante variables de entorno antes de iniciar Tomcat:

- `BANCO_DB_URL` (opcional; por defecto `jdbc:mysql://localhost:3306/banco_academico_db?useSSL=false&serverTimezone=UTC`).
- `BANCO_DB_USER` (por defecto `root`).
- `BANCO_DB_PASSWORD` (por defecto `1234`; cambia este valor según la contraseña local de MySQL).

El controlador JDBC de MySQL está incluido en `WEB-INF/lib` del WAR.

## Despliegue y prueba manual

1. Ejecuta el script SQL de la base de datos.
2. Configura las variables de conexión indicadas arriba.
3. Copia `BancoAcademico.war` a la carpeta `webapps` de Tomcat o despliega el WAR desde el administrador.
4. Inicia sesión con un usuario existente cuyo rol sea `CAJERO`. Al regresar el LoginServlet a `inicio.jsp`, `CajeroFilter` redirige esa sesión a `/cajero`.
5. Usa el módulo del cajero; el acceso directo a `/cajero` también exige el rol `CAJERO`.
6. Prueba la búsqueda por código, DUI o nombre; consulta una cuenta; registra un depósito; prueba un retiro válido y otro superior al saldo; intenta retirar desde una cuenta inactiva o de un cliente inactivo; consulta movimientos; y prueba una transferencia entre dos cuentas activas.

> Nota: el ZIP original no incluye datos de prueba ni una base de datos MySQL activa. La compilación de las clases Java se verificó, pero las operaciones SQL deben probarse contra la instancia MySQL del equipo.
