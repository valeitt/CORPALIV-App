USE bd_users;
INSERT IGNORE INTO users (email, password, role) VALUES
('admin@corpaliv.cl', '664819d8c5343676c9225b5ed00a5cdc6f3a1ff3', 'ADMIN');

USE bd_cliente;
INSERT INTO programas (titulo, descripcion, categoria, imagen_url) VALUES
('Escuela Especial Jan Van Dijk', 'Educación inclusiva para niños y jóvenes con discapacidad múltiple.', 'Educación', NULL),
('Red de Inclusión Sociolaboral Alba Lab', 'Formación y empleo inclusivo.', 'Trabajo', NULL);

INSERT INTO productos_catalogo (nombre, descripcion, categoria, precio, imagen_url) VALUES
('Taller de inclusión', 'Taller formativo para personas con discapacidad.', 'Taller', 0, NULL),
('Apoyo sociolaboral', 'Acompañamiento para inserción laboral.', 'Apoyo', 0, NULL);

INSERT INTO historias_impacto (titulo, persona, descripcion, imagen_url, fecha) VALUES
('Una historia de inclusión', 'Estudiante de la Escuela Jan Van Dijk', 'Avance en su aprendizaje.', NULL, '2026-11-27'),
('Primer empleo inclusivo', 'Participante de Alba Lab', 'Inserción laboral lograda.', NULL, '2026-11-27');

USE bd_compra;
INSERT INTO contactos (nombre, email, asunto, mensaje, fecha) VALUES
('Valentina', 'vale@corpaliv.cl', 'Consulta', 'Quisiera saber más sobre CORPALIV.', '2026-11-27');

INSERT INTO solicitudes_colaboracion (nombre, email, telefono, organizacion, tipo, mensaje, estado, fecha) VALUES
('Diego', 'diego@corpaliv.cl', '123456789', 'Corporación', 'Donación', 'Quiero colaborar.', 'RECIBIDA', '2026-11-27');
