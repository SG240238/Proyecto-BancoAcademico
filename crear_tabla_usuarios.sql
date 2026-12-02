-- ============================================================================
-- Banco Académico - Creación de la tabla `usuarios`
-- ----------------------------------------------------------------------------
-- La aplicación Java (UsuarioDAO y ClienteSesionDAO) requiere esta tabla para
-- autenticar usuarios y para asociar una sesión con rol CLIENTE a un cliente.
--
-- Columnas usadas por el código:
--   id_usuario  -> identificador interno (PK, autoincremental)
--   usuario     -> nombre de acceso (único)
--   password    -> contraseña en texto plano (según el código actual)
--   rol         -> ADMINISTRADOR | CAJERO | CLIENTE
--   estado      -> ACTIVO | INACTIVO (UsuarioDAO solo permite 'ACTIVO')
--   id_cliente  -> FK opcional a clientes; obligatoria en la práctica para CLIENTE
--
-- NOTA SOBRE LOS DATOS DE PRUEBA:
--   Este script NO incluye INSERT con usuarios ni contraseñas reales.
--   Debes insertar usuarios de prueba por cada rol (ADMINISTRADOR, CAJERO,
--   CLIENTE) ajustando los valores a tu entorno. Para el rol CLIENTE, el campo
--   id_cliente debe apuntar a un registro existente de `clientes` (por ejemplo,
--   creado por datos_prueba_cliente.sql). Ejemplo a ejecutar por separado:
--
--     INSERT INTO usuarios (usuario, password, rol, estado, id_cliente) VALUES
--       ('admin',   'CAMBIA_ESTO', 'ADMINISTRADOR', 'ACTIVO', NULL),
--       ('cajero',  'CAMBIA_ESTO', 'CAJERO',        'ACTIVO', NULL);
--
--     INSERT INTO usuarios (usuario, password, rol, estado, id_cliente)
--     SELECT 'clienteA', 'CAMBIA_ESTO', 'CLIENTE', 'ACTIVO', id_cliente
--     FROM clientes WHERE codigo_cliente = 'QA-P4-20260714-A';
-- ============================================================================

USE banco_academico_db;

CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario INT NOT NULL AUTO_INCREMENT,
    usuario    VARCHAR(50)  NOT NULL,
    password   VARCHAR(100) NOT NULL,
    rol        ENUM('ADMINISTRADOR', 'CAJERO', 'CLIENTE') NOT NULL,
    estado     ENUM('ACTIVO', 'INACTIVO') NOT NULL DEFAULT 'ACTIVO',
    id_cliente INT NULL,

    CONSTRAINT pk_usuarios
        PRIMARY KEY (id_usuario),

    CONSTRAINT uq_usuarios_usuario
        UNIQUE (usuario),

    CONSTRAINT fk_usuarios_clientes
        FOREIGN KEY (id_cliente)
        REFERENCES clientes (id_cliente)
        ON UPDATE CASCADE
        ON DELETE SET NULL
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;
