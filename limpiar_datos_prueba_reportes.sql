USE banco_academico_db;

DROP PROCEDURE IF EXISTS limpiar_datos_prueba_reportes_20261201;

DELIMITER //
CREATE PROCEDURE limpiar_datos_prueba_reportes_20261201()
BEGIN
    DECLARE cuentas_externas INT DEFAULT 0;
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
        (cl.codigo_cliente = 'QA-RPT-20261201-01'
            AND cl.dui = '99999999-9'
            AND cl.nombre_completo = 'Cliente Prueba Reportes Activo')
        OR
        (cl.codigo_cliente = 'QA-RPT-20261201-02'
            AND cl.dui = '99999998-8'
            AND cl.nombre_completo = 'Cliente Prueba Reportes Inactivo')
    )
    AND c.numero_cuenta NOT IN (
        'QA202612010001',
        'QA202612010002',
        'QA202612010003'
    );

    IF cuentas_externas > 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT =
                'Limpieza cancelada: un cliente QA tiene cuentas fuera del conjunto de prueba.';
    END IF;

    SELECT COUNT(*)
    INTO referencias_externas
    FROM transacciones t
    INNER JOIN cuentas destino ON destino.id_cuenta = t.cuenta_relacionada
    WHERE destino.numero_cuenta IN (
        'QA202612010001',
        'QA202612010002',
        'QA202612010003'
    )
    AND NOT EXISTS (
        SELECT 1
        FROM cuentas origen
        WHERE origen.id_cuenta = t.id_cuenta
          AND origen.numero_cuenta IN (
              'QA202612010001',
              'QA202612010002',
              'QA202612010003'
          )
    );

    IF referencias_externas > 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT =
                'Limpieza cancelada: hay transacciones de otras cuentas que referencian cuentas QA.';
    END IF;

    DELETE t
    FROM transacciones t
    INNER JOIN cuentas c ON c.id_cuenta = t.id_cuenta
    WHERE c.numero_cuenta IN (
        'QA202612010001',
        'QA202612010002',
        'QA202612010003'
    );

    DELETE FROM cuentas
    WHERE numero_cuenta IN (
        'QA202612010001',
        'QA202612010002',
        'QA202612010003'
    );

    DELETE FROM clientes
    WHERE (codigo_cliente = 'QA-RPT-20261201-01'
        AND dui = '99999999-9'
        AND nombre_completo = 'Cliente Prueba Reportes Activo')
       OR (codigo_cliente = 'QA-RPT-20261201-02'
        AND dui = '99999998-8'
        AND nombre_completo = 'Cliente Prueba Reportes Inactivo');

    COMMIT;
END//
DELIMITER ;

CALL limpiar_datos_prueba_reportes_20261201();
DROP PROCEDURE limpiar_datos_prueba_reportes_20261201;
