USE banco_academico_db;

DROP PROCEDURE IF EXISTS limpiar_datos_prueba_cliente_20260714;

DELIMITER //
CREATE PROCEDURE limpiar_datos_prueba_cliente_20260714()
BEGIN
    DECLARE cuentas_externas INT DEFAULT 0;
    DECLARE referencias_externas INT DEFAULT 0;
    DECLARE cuentas_ajenas INT DEFAULT 0;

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
        (cl.codigo_cliente = 'QA-P4-20260714-A'
            AND cl.dui = 'Q4-260714A'
            AND cl.nombre_completo = 'QA Persona 4 Cliente A')
        OR
        (cl.codigo_cliente = 'QA-P4-20260714-B'
            AND cl.dui = 'Q4-260714B'
            AND cl.nombre_completo = 'QA Persona 4 Cliente B')
        OR
        (cl.codigo_cliente = 'QA-P4-20260714-C'
            AND cl.dui = 'Q4-260714C'
            AND cl.nombre_completo = 'QA Persona 4 Cliente Inactivo')
    )
    AND c.numero_cuenta NOT IN (
        'QA2026P4A001',
        'QA2026P4A002',
        'QA2026P4B001',
        'QA2026P4C001'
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
        'QA2026P4A001',
        'QA2026P4A002',
        'QA2026P4B001',
        'QA2026P4C001'
    )
    AND NOT EXISTS (
        SELECT 1
        FROM clientes cl
        WHERE cl.id_cliente = c.id_cliente
          AND (
              (cl.codigo_cliente = 'QA-P4-20260714-A'
                  AND cl.dui = 'Q4-260714A'
                  AND cl.nombre_completo = 'QA Persona 4 Cliente A')
              OR
              (cl.codigo_cliente = 'QA-P4-20260714-B'
                  AND cl.dui = 'Q4-260714B'
                  AND cl.nombre_completo = 'QA Persona 4 Cliente B')
              OR
              (cl.codigo_cliente = 'QA-P4-20260714-C'
                  AND cl.dui = 'Q4-260714C'
                  AND cl.nombre_completo = 'QA Persona 4 Cliente Inactivo')
          )
    );

    IF cuentas_ajenas > 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT =
                'Limpieza cancelada: un número de cuenta QA está asociado a un cliente distinto.';
    END IF;

    SELECT COUNT(*)
    INTO referencias_externas
    FROM transacciones t
    INNER JOIN cuentas destino ON destino.id_cuenta = t.cuenta_relacionada
    WHERE destino.numero_cuenta IN (
        'QA2026P4A001',
        'QA2026P4A002',
        'QA2026P4B001',
        'QA2026P4C001'
    )
    AND NOT EXISTS (
        SELECT 1
        FROM cuentas origen
        WHERE origen.id_cuenta = t.id_cuenta
          AND origen.numero_cuenta IN (
              'QA2026P4A001',
              'QA2026P4A002',
              'QA2026P4B001',
              'QA2026P4C001'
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
        'QA2026P4A001',
        'QA2026P4A002',
        'QA2026P4B001',
        'QA2026P4C001'
    );

    DELETE FROM cuentas
    WHERE numero_cuenta IN (
        'QA2026P4A001',
        'QA2026P4A002',
        'QA2026P4B001',
        'QA2026P4C001'
    );

    DELETE FROM clientes
    WHERE (codigo_cliente = 'QA-P4-20260714-A'
            AND dui = 'Q4-260714A'
            AND nombre_completo = 'QA Persona 4 Cliente A')
       OR (codigo_cliente = 'QA-P4-20260714-B'
            AND dui = 'Q4-260714B'
            AND nombre_completo = 'QA Persona 4 Cliente B')
       OR (codigo_cliente = 'QA-P4-20260714-C'
            AND dui = 'Q4-260714C'
            AND nombre_completo = 'QA Persona 4 Cliente Inactivo');

    COMMIT;
END//
DELIMITER ;

CALL limpiar_datos_prueba_cliente_20260714();
DROP PROCEDURE limpiar_datos_prueba_cliente_20260714;
