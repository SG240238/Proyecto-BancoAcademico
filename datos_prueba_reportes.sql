USE banco_academico_db;

START TRANSACTION;

INSERT INTO clientes
    (codigo_cliente, dui, nombre_completo, telefono,
     correo_electronico, direccion, estado)
VALUES
    ('QA-RPT-20261201-01', '99999999-9', 'Cliente Prueba Reportes Activo',
     '70000001', 'qa-reportes-1@example.test', 'Dirección de prueba 1',
     'Activo');
SET @cliente_reporte_activo = LAST_INSERT_ID();

INSERT INTO clientes
    (codigo_cliente, dui, nombre_completo, telefono,
     correo_electronico, direccion, estado)
VALUES
    ('QA-RPT-20261201-02', '99999998-8', 'Cliente Prueba Reportes Inactivo',
     '70000002', 'qa-reportes-2@example.test', 'Dirección de prueba 2',
     'Inactivo');
SET @cliente_reporte_inactivo = LAST_INSERT_ID();

INSERT INTO cuentas (numero_cuenta, id_cliente, saldo, estado)
VALUES ('QA202612010001', @cliente_reporte_activo, 850.00, 'ACTIVA');
SET @cuenta_reporte_activa = LAST_INSERT_ID();

INSERT INTO cuentas (numero_cuenta, id_cliente, saldo, estado)
VALUES ('QA202612010002', @cliente_reporte_activo, 460.00, 'ACTIVA');
SET @cuenta_reporte_destino = LAST_INSERT_ID();

INSERT INTO cuentas (numero_cuenta, id_cliente, saldo, estado)
VALUES ('QA202612010003', @cliente_reporte_inactivo, 125.00, 'BLOQUEADA');
SET @cuenta_reporte_bloqueada = LAST_INSERT_ID();

INSERT INTO transacciones
    (id_cuenta, tipo, monto, cuenta_relacionada)
VALUES
    (@cuenta_reporte_activa, 'DEPOSITO', 100.00, NULL),
    (@cuenta_reporte_activa, 'RETIRO', 25.00, NULL),
    (@cuenta_reporte_activa, 'TRANSFERENCIA_ENVIADA', 40.00,
     @cuenta_reporte_destino),
    (@cuenta_reporte_destino, 'TRANSFERENCIA_RECIBIDA', 40.00,
     @cuenta_reporte_activa);

COMMIT;
