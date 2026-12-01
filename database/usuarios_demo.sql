-- VitalVena - usuarios demo con contrasenas ya cifradas (BCrypt).
-- Ejecutar DESPUES de database/vitalvena.sql, sobre la base de la aplicacion.
-- No contiene contrasenas en texto plano.
-- Las credenciales demo se entregan por un canal separado.

SET NAMES utf8mb4;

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
