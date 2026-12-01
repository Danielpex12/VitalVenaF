-- VitalVena - esquema completo para pegar en la consola MySQL de Clever Cloud.
-- No crea ni selecciona base de datos: usa la base asignada por el add-on.
-- Incluye datos demo opcionales al final del archivo.

SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS pacientes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(255) NOT NULL,
    tipo_documento VARCHAR(20) NOT NULL DEFAULT 'CC',
    documento VARCHAR(255) NOT NULL,
    nombres VARCHAR(255),
    apellidos VARCHAR(255),
    fecha_nacimiento DATE,
    telefono VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    PRIMARY KEY (id),
    KEY idx_paciente_documento (documento),
    UNIQUE KEY uk_paciente_documento (tipo_documento, documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    rol VARCHAR(255) NOT NULL,
    paciente_id BIGINT NULL,
    activo BIT(1) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuario_email (email),
    UNIQUE KEY uk_usuario_paciente (paciente_id),
    CONSTRAINT fk_usuario_paciente FOREIGN KEY (paciente_id) REFERENCES pacientes (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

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

CREATE TABLE IF NOT EXISTS citas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    paciente_id BIGINT NOT NULL,
    medico_id BIGINT NOT NULL,
    servicio_id BIGINT NULL,
    precio_servicio DECIMAL(12,2) NULL,
    fecha DATE NOT NULL,
    hora TIME(6) NOT NULL,
    motivo VARCHAR(255),
    estado VARCHAR(255) NOT NULL,
    hora_inicio DATETIME(6) NULL,
    hora_fin DATETIME(6) NULL,
    bloque_activo TINYINT NULL,
    PRIMARY KEY (id),
    KEY idx_cita_medico_fecha (medico_id, fecha),
    KEY idx_cita_paciente_fecha (paciente_id, fecha),
    UNIQUE KEY uk_cita_bloque_activo (medico_id, fecha, hora, bloque_activo),
    CONSTRAINT fk_cita_paciente FOREIGN KEY (paciente_id) REFERENCES pacientes (id),
    CONSTRAINT fk_cita_medico FOREIGN KEY (medico_id) REFERENCES usuarios (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS cita_historial (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cita_id BIGINT NOT NULL,
    fecha_anterior DATE NOT NULL,
    hora_anterior TIME(6) NOT NULL,
    fecha_nueva DATE NOT NULL,
    hora_nueva TIME(6) NOT NULL,
    motivo VARCHAR(500) NOT NULL,
    autor_id BIGINT NOT NULL,
    creado_en DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_cita_historial_cita (cita_id),
    CONSTRAINT fk_cita_historial_cita FOREIGN KEY (cita_id) REFERENCES citas (id),
    CONSTRAINT fk_cita_historial_autor FOREIGN KEY (autor_id) REFERENCES usuarios (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS triaje (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cita_id BIGINT NOT NULL,
    peso DECIMAL(6,2) NOT NULL,
    sistolica INT NOT NULL,
    diastolica INT NOT NULL,
    motivo VARCHAR(500),
    autor_id BIGINT NOT NULL,
    creado_en DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_triaje_cita (cita_id),
    CONSTRAINT fk_triaje_cita FOREIGN KEY (cita_id) REFERENCES citas (id),
    CONSTRAINT fk_triaje_autor FOREIGN KEY (autor_id) REFERENCES usuarios (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS nota_preparacion (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cita_id BIGINT NOT NULL,
    texto VARCHAR(1000) NOT NULL,
    autor_id BIGINT NOT NULL,
    creado_en DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_nota_preparacion_cita (cita_id),
    CONSTRAINT fk_nota_preparacion_cita FOREIGN KEY (cita_id) REFERENCES citas (id),
    CONSTRAINT fk_nota_preparacion_autor FOREIGN KEY (autor_id) REFERENCES usuarios (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS diagnostico (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cita_id BIGINT NOT NULL,
    ceap_c VARCHAR(10) NOT NULL,
    ceap_e VARCHAR(10) NOT NULL,
    ceap_a VARCHAR(10) NOT NULL,
    ceap_p VARCHAR(10) NOT NULL,
    observaciones VARCHAR(1000),
    autor_id BIGINT NOT NULL,
    creado_en DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_diagnostico_cita (cita_id),
    CONSTRAINT fk_diagnostico_cita FOREIGN KEY (cita_id) REFERENCES citas (id),
    CONSTRAINT fk_diagnostico_autor FOREIGN KEY (autor_id) REFERENCES usuarios (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS adjunto (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cita_id BIGINT NOT NULL,
    nombre_original VARCHAR(255) NOT NULL,
    nombre_guardado VARCHAR(255) NOT NULL,
    content_type VARCHAR(120) NOT NULL,
    tamano BIGINT NOT NULL,
    autor_id BIGINT NOT NULL,
    creado_en DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_adjunto_cita (cita_id),
    CONSTRAINT fk_adjunto_cita FOREIGN KEY (cita_id) REFERENCES citas (id),
    CONSTRAINT fk_adjunto_autor FOREIGN KEY (autor_id) REFERENCES usuarios (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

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

CREATE TABLE IF NOT EXISTS adenda (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cita_id BIGINT NOT NULL,
    entidad_tipo VARCHAR(30) NOT NULL,
    entidad_id BIGINT NOT NULL,
    motivo VARCHAR(500) NOT NULL,
    texto VARCHAR(2000) NOT NULL,
    autor_id BIGINT NOT NULL,
    creado_en DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_adenda_cita (cita_id),
    KEY idx_adenda_entidad (entidad_tipo, entidad_id),
    CONSTRAINT fk_adenda_cita FOREIGN KEY (cita_id) REFERENCES citas (id),
    CONSTRAINT fk_adenda_autor FOREIGN KEY (autor_id) REFERENCES usuarios (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS evento_auditoria (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario VARCHAR(255),
    rol VARCHAR(50),
    accion VARCHAR(100) NOT NULL,
    entidad VARCHAR(100),
    entidad_id BIGINT,
    paciente_id BIGINT,
    resultado VARCHAR(30) NOT NULL,
    fecha_hora DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_evento_auditoria_fecha (fecha_hora),
    KEY idx_evento_auditoria_usuario (usuario),
    KEY idx_evento_auditoria_paciente (paciente_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TRIGGER IF EXISTS vv_audit_no_update;
CREATE TRIGGER vv_audit_no_update BEFORE UPDATE ON evento_auditoria
FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'RN-18';

DROP TRIGGER IF EXISTS vv_audit_no_delete;
CREATE TRIGGER vv_audit_no_delete BEFORE DELETE ON evento_auditoria
FOR EACH ROW SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'RN-18';

-- Datos demo opcionales. Puedes omitir esta sección si no quieres usuarios demo.
INSERT INTO pacientes
    (nombre, tipo_documento, documento, nombres, apellidos, fecha_nacimiento, telefono, email)
VALUES
    ('Maria Fernanda Lopez', 'CC', '1000000001', 'Maria Fernanda', 'Lopez',
     '1990-04-12', '3001112233', 'maria@demo.com')
ON DUPLICATE KEY UPDATE id = LAST_INSERT_ID(id);

SET @paciente_demo_id := LAST_INSERT_ID();

INSERT INTO usuarios (nombre, email, password, rol, paciente_id, activo) VALUES
    ('Administrador General', 'admin@vitalvena.com',
     '$2a$10$jO56XY23dgO0mQcKyDDFouGV8YelUP7iuglN8usoMg/tz9wcZYu0O',
     'ADMINISTRADOR', NULL, 1)
ON DUPLICATE KEY UPDATE
    nombre = VALUES(nombre), password = VALUES(password),
    rol = VALUES(rol), paciente_id = NULL, activo = 1;

INSERT INTO usuarios (nombre, email, password, rol, paciente_id, activo) VALUES
    ('Dra. Laura Gomez', 'medico@vitalvena.com',
     '$2a$10$dLGjZXecLeNXkEp3kQwRAu0faQ2G4xAq0/UonG1lLKI5supzxX7Ou',
     'MEDICO', NULL, 1)
ON DUPLICATE KEY UPDATE
    nombre = VALUES(nombre), password = VALUES(password),
    rol = VALUES(rol), paciente_id = NULL, activo = 1;

INSERT INTO usuarios (nombre, email, password, rol, paciente_id, activo) VALUES
    ('Carlos Ruiz', 'recepcion@vitalvena.com',
     '$2a$10$Wpw1Cz5Q/VoWDLtMv2O18OzmY0Jz2r87DEqOEC2NU1hXsySOpPf6K',
     'RECEPCIONISTA', NULL, 1)
ON DUPLICATE KEY UPDATE
    nombre = VALUES(nombre), password = VALUES(password),
    rol = VALUES(rol), paciente_id = NULL, activo = 1;

INSERT INTO usuarios (nombre, email, password, rol, paciente_id, activo) VALUES
    ('Ana Torres', 'enfermeria@vitalvena.com',
     '$2a$10$qntHFgiuYVo3QDetTuLKQ.0ZZLf0wYqOg1RtSRYyWrNdaPfempx.m',
     'AUXILIAR_ENFERMERIA', NULL, 1)
ON DUPLICATE KEY UPDATE
    nombre = VALUES(nombre), password = VALUES(password),
    rol = VALUES(rol), paciente_id = NULL, activo = 1;

INSERT INTO usuarios (nombre, email, password, rol, paciente_id, activo) VALUES
    ('Paciente Demo', 'paciente@vitalvena.com',
     '$2a$10$LhqhKBcwMw6a6J9yG.bkt.Kv9zTDjhyRAnQWpwQbzzCjW0c78Yt.y',
     'PACIENTE', @paciente_demo_id, 1)
ON DUPLICATE KEY UPDATE
    nombre = VALUES(nombre), password = VALUES(password),
    rol = VALUES(rol), paciente_id = @paciente_demo_id, activo = 1;
