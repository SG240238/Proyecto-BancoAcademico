USE banco_academico_db;

START TRANSACTION;

INSERT INTO clientes
    (codigo_cliente, dui, nombre_completo, telefono,
     correo_electronico, direccion, estado)
VALUES
    ('QA-P4-20260714-A', 'Q4-260714A', 'QA Persona 4 Cliente A',
     '70004001', 'qa-p4-a-20260714@example.test',
     'Dirección de prueba Persona 4 A', 'Activo');
SET @cliente_p4_a = LAST_INSERT_ID();

INSERT INTO clientes
    (codigo_cliente, dui, nombre_completo, telefono,
     correo_electronico, direccion, estado)
VALUES
    ('QA-P4-20260714-B', 'Q4-260714B', 'QA Persona 4 Cliente B',
     '70004002', 'qa-p4-b-20260714@example.test',
     'Dirección de prueba Persona 4 B', 'Activo');
SET @cliente_p4_b = LAST_INSERT_ID();

INSERT INTO clientes
    (codigo_cliente, dui, nombre_completo, telefono,
     correo_electronico, direccion, estado)
VALUES
    ('QA-P4-20260714-C', 'Q4-260714C', 'QA Persona 4 Cliente Inactivo',
     '70004003', 'qa-p4-c-20260714@example.test',
     'Dirección de prueba Persona 4 C', 'Inactivo');
SET @cliente_p4_inactivo = LAST_INSERT_ID();

INSERT INTO cuentas (numero_cuenta, id_cliente, saldo, estado)
VALUES ('QA2026P4A001', @cliente_p4_a, 425.00, 'ACTIVA');
SET @cuenta_p4_a_activa = LAST_INSERT_ID();

INSERT INTO cuentas (numero_cuenta, id_cliente, saldo, estado)
VALUES ('QA2026P4A002', @cliente_p4_a, 10.00, 'INACTIVA');
SET @cuenta_p4_a_inactiva = LAST_INSERT_ID();

INSERT INTO cuentas (numero_cuenta, id_cliente, saldo, estado)
VALUES ('QA2026P4B001', @cliente_p4_b, 125.00, 'ACTIVA');
SET @cuenta_p4_b_activa = LAST_INSERT_ID();

INSERT INTO cuentas (numero_cuenta, id_cliente, saldo, estado)
VALUES ('QA2026P4C001', @cliente_p4_inactivo, 200.00, 'ACTIVA');
SET @cuenta_p4_c_activa = LAST_INSERT_ID();

INSERT INTO transacciones
    (id_cuenta, tipo, monto, cuenta_relacionada)
VALUES
    (@cuenta_p4_a_activa, 'DEPOSITO', 500.00, NULL),
    (@cuenta_p4_a_activa, 'RETIRO', 50.00, NULL),
    (@cuenta_p4_a_activa, 'TRANSFERENCIA_ENVIADA', 25.00,
     @cuenta_p4_b_activa),
    (@cuenta_p4_b_activa, 'TRANSFERENCIA_RECIBIDA', 25.00,
     @cuenta_p4_a_activa);

COMMIT;

-- usuarios is not defined in the versioned schema. Link existing test logins
-- to these client IDs only after confirming the actual users table and columns.
