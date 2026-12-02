USE banco_academico_db;

DROP PROCEDURE IF EXISTS limpiar_datos_prueba_cajero_20261201;

DELIMITER //
CREATE PROCEDURE limpiar_datos_prueba_cajero_20261201()
BEGIN
    DECLARE cuentas_externas INT DEFAULT 0;
    DECLARE cuentas_ajenas INT DEFAULT 0;
    DECLARE referencias_externas INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT COUNT(*)
    INTO cuentas_externas
    FROM cuentas c
    INNER JOIN clientes cl ON cl.id_cliente = c.id_cliente
    WHERE (
        (cl.codigo_cliente = 'QA-CJ-20261201-A'
            AND cl.dui = 'CJ261201A1'
            AND cl.nombre_completo = 'QA Cajero Cliente A Activo')
        OR
        (cl.codigo_cliente = 'QA-CJ-20261201-B'
            AND cl.dui = 'CJ261201B1'
            AND cl.nombre_completo = 'QA Cajero Cliente B Activo')
        OR
        (cl.codigo_cliente = 'QA-CJ-20261201-I'
            AND cl.dui = 'CJ261201I1'
            AND cl.nombre_completo = 'QA Cajero Cliente Inactivo')
    )
    AND c.numero_cuenta NOT IN (
        'CJ20261201A001',
        'CJ20261201A002',
        'CJ20261201B001',
        'CJ20261201B002',
        'CJ20261201I001'
    );

    IF cuentas_externas > 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT =
                'Limpieza cancelada: un cliente QA tiene cuentas fuera del conjunto de prueba.';
    END IF;

    SELECT COUNT(*)
    INTO cuentas_ajenas
    FROM cuentas c
    WHERE c.numero_cuenta IN (
        'CJ20261201A001',
        'CJ20261201A002',
        'CJ20261201B001',
        'CJ20261201B002',
        'CJ20261201I001'
    )
    AND NOT EXISTS (
        SELECT 1
        FROM clientes cl
        WHERE cl.id_cliente = c.id_cliente
          AND (
              (cl.codigo_cliente = 'QA-CJ-20261201-A'
                  AND cl.dui = 'CJ261201A1'
                  AND cl.nombre_completo = 'QA Cajero Cliente A Activo')
              OR
              (cl.codigo_cliente = 'QA-CJ-20261201-B'
                  AND cl.dui = 'CJ261201B1'
                  AND cl.nombre_completo = 'QA Cajero Cliente B Activo')
              OR
              (cl.codigo_cliente = 'QA-CJ-20261201-I'
                  AND cl.dui = 'CJ261201I1'
                  AND cl.nombre_completo = 'QA Cajero Cliente Inactivo')
          )
    );

    IF cuentas_ajenas > 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT =
                'Limpieza cancelada: una cuenta QA está asociada a un cliente distinto.';
    END IF;

    SELECT COUNT(*)
    INTO referencias_externas
    FROM transacciones t
    INNER JOIN cuentas destino ON destino.id_cuenta = t.cuenta_relacionada
    WHERE destino.numero_cuenta IN (
        'CJ20261201A001',
        'CJ20261201A002',
        'CJ20261201B001',
        'CJ20261201B002',
        'CJ20261201I001'
    )
    AND NOT EXISTS (
        SELECT 1
        FROM cuentas origen
        WHERE origen.id_cuenta = t.id_cuenta
          AND origen.numero_cuenta IN (
              'CJ20261201A001',
              'CJ20261201A002',
              'CJ20261201B001',
              'CJ20261201B002',
              'CJ20261201I001'
          )
    );

    IF referencias_externas > 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT =
                'Limpieza cancelada: hay transacciones ajenas que referencian cuentas QA.';
    END IF;

    DELETE t
    FROM transacciones t
    INNER JOIN cuentas c ON c.id_cuenta = t.id_cuenta
    WHERE c.numero_cuenta IN (
        'CJ20261201A001',
        'CJ20261201A002',
        'CJ20261201B001',
        'CJ20261201B002',
        'CJ20261201I001'
    );

    DELETE FROM cuentas
    WHERE numero_cuenta IN (
        'CJ20261201A001',
        'CJ20261201A002',
        'CJ20261201B001',
        'CJ20261201B002',
        'CJ20261201I001'
    );

    DELETE FROM clientes
    WHERE (codigo_cliente = 'QA-CJ-20261201-A'
            AND dui = 'CJ261201A1'
            AND nombre_completo = 'QA Cajero Cliente A Activo')
       OR (codigo_cliente = 'QA-CJ-20261201-B'
            AND dui = 'CJ261201B1'
            AND nombre_completo = 'QA Cajero Cliente B Activo')
       OR (codigo_cliente = 'QA-CJ-20261201-I'
            AND dui = 'CJ261201I1'
            AND nombre_completo = 'QA Cajero Cliente Inactivo');

    COMMIT;
END//
DELIMITER ;

CALL limpiar_datos_prueba_cajero_20261201();
DROP PROCEDURE limpiar_datos_prueba_cajero_20261201;
