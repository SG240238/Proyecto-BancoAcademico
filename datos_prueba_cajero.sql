USE banco_academico_db;

START TRANSACTION;

INSERT INTO clientes
    (codigo_cliente, dui, nombre_completo, telefono,
     correo_electronico, direccion, estado)
VALUES
    ('QA-CJ-20261201-A', 'CJ261201A1',
     'QA Cajero Cliente A Activo', '70003001',
     'qa-cajero-a-20261201@example.test',
     'Dirección QA cajero A', 'Activo');
SET @cliente_cajero_a = LAST_INSERT_ID();

INSERT INTO clientes
    (codigo_cliente, dui, nombre_completo, telefono,
     correo_electronico, direccion, estado)
VALUES
    ('QA-CJ-20261201-B', 'CJ261201B1',
     'QA Cajero Cliente B Activo', '70003002',
     'qa-cajero-b-20261201@example.test',
     'Dirección QA cajero B', 'Activo');
SET @cliente_cajero_b = LAST_INSERT_ID();

INSERT INTO clientes
    (codigo_cliente, dui, nombre_completo, telefono,
     correo_electronico, direccion, estado)
VALUES
    ('QA-CJ-20261201-I', 'CJ261201I1',
     'QA Cajero Cliente Inactivo', '70003003',
     'qa-cajero-inactivo-20261201@example.test',
     'Dirección QA cajero cliente inactivo', 'Inactivo');
SET @cliente_cajero_inactivo = LAST_INSERT_ID();

INSERT INTO cuentas (numero_cuenta, id_cliente, saldo, estado)
VALUES ('CJ20261201A001', @cliente_cajero_a, 1000.00, 'ACTIVA');
SET @cuenta_cajero_a_activa = LAST_INSERT_ID();

INSERT INTO cuentas (numero_cuenta, id_cliente, saldo, estado)
VALUES ('CJ20261201A002', @cliente_cajero_a, 25.00, 'INACTIVA');
SET @cuenta_cajero_a_inactiva = LAST_INSERT_ID();

INSERT INTO cuentas (numero_cuenta, id_cliente, saldo, estado)
VALUES ('CJ20261201B001', @cliente_cajero_b, 500.00, 'ACTIVA');
SET @cuenta_cajero_b_activa = LAST_INSERT_ID();

INSERT INTO cuentas (numero_cuenta, id_cliente, saldo, estado)
VALUES ('CJ20261201B002', @cliente_cajero_b, 50.00, 'BLOQUEADA');
SET @cuenta_cajero_b_bloqueada = LAST_INSERT_ID();

INSERT INTO cuentas (numero_cuenta, id_cliente, saldo, estado)
VALUES ('CJ20261201I001', @cliente_cajero_inactivo, 500.00, 'ACTIVA');
SET @cuenta_cajero_inactivo_activa = LAST_INSERT_ID();

INSERT INTO transacciones
    (id_cuenta, tipo, monto, cuenta_relacionada)
VALUES
    (@cuenta_cajero_a_activa, 'DEPOSITO', 1000.00, NULL),
    (@cuenta_cajero_a_inactiva, 'DEPOSITO', 25.00, NULL),
    (@cuenta_cajero_b_activa, 'DEPOSITO', 500.00, NULL),
    (@cuenta_cajero_b_bloqueada, 'DEPOSITO', 50.00, NULL),
    (@cuenta_cajero_inactivo_activa, 'DEPOSITO', 500.00, NULL);

COMMIT;
