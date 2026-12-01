-- VitalVena - actualización de una base creada con Flyway V1/V2 o sin Sprint 3.
-- Ejecutar UNA sola vez sobre la base existente (por ejemplo, vitalvena).
--
-- Convierte la columna generada bloque_activo en una columna normal,
-- elimina el historial de Flyway y añade el esquema del Sprint 3.

ALTER TABLE citas ADD KEY idx_cita_medico_fecha (medico_id, fecha);

ALTER TABLE citas DROP INDEX uk_cita_bloque_activo;
ALTER TABLE citas DROP COLUMN bloque_activo;
ALTER TABLE citas ADD COLUMN bloque_activo TINYINT NULL;

UPDATE citas
SET bloque_activo = CASE WHEN estado <> 'CANCELADA' THEN 1 ELSE NULL END;

ALTER TABLE citas
    ADD UNIQUE KEY uk_cita_bloque_activo (medico_id, fecha, hora, bloque_activo);

ALTER TABLE citas
    ADD COLUMN servicio_id BIGINT NULL,
    ADD COLUMN precio_servicio DECIMAL(12,2) NULL;

ALTER TABLE pacientes DROP INDEX uk_paciente_documento;
ALTER TABLE pacientes ADD COLUMN tipo_documento VARCHAR(20) NOT NULL DEFAULT 'CC';
ALTER TABLE pacientes ADD COLUMN nombres VARCHAR(255);
ALTER TABLE pacientes ADD COLUMN apellidos VARCHAR(255);
ALTER TABLE pacientes ADD COLUMN fecha_nacimiento DATE;
UPDATE pacientes SET nombres = nombre WHERE nombres IS NULL;
ALTER TABLE pacientes ADD KEY idx_paciente_documento (documento);
ALTER TABLE pacientes
    ADD UNIQUE KEY uk_paciente_documento (tipo_documento, documento);

ALTER TABLE usuarios ADD COLUMN paciente_id BIGINT NULL;
ALTER TABLE usuarios ADD UNIQUE KEY uk_usuario_paciente (paciente_id);
ALTER TABLE usuarios
    ADD CONSTRAINT fk_usuario_paciente FOREIGN KEY (paciente_id) REFERENCES pacientes (id);

CREATE TABLE IF NOT EXISTS password_reset_token (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    creado_en DATETIME(6) NOT NULL,
    expira_en DATETIME(6) NOT NULL,
    usado_en DATETIME(6) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_password_reset_token_hash (token_hash),
    KEY idx_password_reset_usuario (usuario_id),
    CONSTRAINT fk_password_reset_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

ALTER TABLE diagnostico ADD COLUMN observaciones VARCHAR(1000) NULL;

DROP TABLE IF EXISTS flyway_schema_history;

CREATE TABLE IF NOT EXISTS servicios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(255) NOT NULL,
    precio_actual DECIMAL(12,2) NOT NULL,
    activo BIT(1) NOT NULL,
    creado_en DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_servicio_nombre (nombre),
    CONSTRAINT ck_servicio_precio CHECK (precio_actual > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

ALTER TABLE citas
    ADD KEY idx_cita_servicio (servicio_id),
    ADD CONSTRAINT fk_cita_servicio FOREIGN KEY (servicio_id) REFERENCES servicios (id);

CREATE TABLE IF NOT EXISTS servicio_precio (
    id BIGINT NOT NULL AUTO_INCREMENT,
    servicio_id BIGINT NOT NULL,
    precio DECIMAL(12,2) NOT NULL,
    vigente_desde DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_servicio_precio_servicio (servicio_id),
    CONSTRAINT fk_servicio_precio_servicio FOREIGN KEY (servicio_id) REFERENCES servicios (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS sesion_tratamiento (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cita_id BIGINT NOT NULL,
    paciente_id BIGINT NOT NULL,
    servicio_id BIGINT NOT NULL,
    precio_registrado DECIMAL(12,2) NOT NULL,
    zona VARCHAR(255) NOT NULL,
    observaciones VARCHAR(1000),
    numero_sesion INT NOT NULL,
    autor_id BIGINT NOT NULL,
    creado_en DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_sesion_cita (cita_id),
    KEY idx_sesion_paciente (paciente_id),
    UNIQUE KEY uk_sesion_numero (paciente_id, servicio_id, numero_sesion),
    CONSTRAINT ck_sesion_numero CHECK (numero_sesion > 0),
    CONSTRAINT fk_sesion_cita FOREIGN KEY (cita_id) REFERENCES citas (id),
    CONSTRAINT fk_sesion_paciente FOREIGN KEY (paciente_id) REFERENCES pacientes (id),
    CONSTRAINT fk_sesion_servicio FOREIGN KEY (servicio_id) REFERENCES servicios (id),
    CONSTRAINT fk_sesion_autor FOREIGN KEY (autor_id) REFERENCES usuarios (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS insumos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(255) NOT NULL,
    stock INT NOT NULL,
    stock_minimo INT NOT NULL,
    activo BIT(1) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_insumo_nombre (nombre),
    CONSTRAINT ck_insumo_stock CHECK (stock >= 0 AND stock_minimo >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS movimiento_inventario (
    id BIGINT NOT NULL AUTO_INCREMENT,
    insumo_id BIGINT NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    cantidad INT NOT NULL,
    usuario_id BIGINT NOT NULL,
    cita_id BIGINT,
    motivo VARCHAR(500),
    creado_en DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_movimiento_insumo (insumo_id),
    CONSTRAINT ck_movimiento_cantidad CHECK (cantidad <> 0),
    CONSTRAINT ck_movimiento_consumo CHECK (tipo <> 'CONSUMO' OR cita_id IS NOT NULL),
    CONSTRAINT ck_movimiento_ajuste CHECK (tipo <> 'AJUSTE' OR (motivo IS NOT NULL AND CHAR_LENGTH(TRIM(motivo)) > 0)),
    CONSTRAINT fk_movimiento_insumo FOREIGN KEY (insumo_id) REFERENCES insumos (id),
    CONSTRAINT fk_movimiento_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id),
    CONSTRAINT fk_movimiento_cita FOREIGN KEY (cita_id) REFERENCES citas (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TRIGGER IF EXISTS vv_audit_no_update;
CREATE TRIGGER vv_audit_no_update BEFORE UPDATE ON evento_auditoria
FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'RN-18';

DROP TRIGGER IF EXISTS vv_audit_no_delete;
CREATE TRIGGER vv_audit_no_delete BEFORE DELETE ON evento_auditoria
FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'RN-18';
