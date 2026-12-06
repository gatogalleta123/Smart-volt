-- =========================================================
-- DATOS SINTÉTICOS DE PRUEBA (SmartVolt)
-- Contraseña de TODOS los usuarios: SmartVolt@2026
-- Hash BCrypt ($2a$, costo 10) verificado contra esa contraseña.
-- Las marcas se generan con CURRENT_DATE para que siempre haya datos de "hoy".
-- =========================================================

-- 1. Faenas
INSERT INTO faenas (nombre, direccion, lat_centro, lon_centro, radio_metros, activa) VALUES
('Duoc UC - Padre Alonso de Ovalle', 'Padre Alonso de Ovalle 1586, Santiago', -33.4475, -70.6578, 150.0, TRUE),
('Faena Subestación Norte', 'Av. La Montaña 1200, Lampa, Región Metropolitana', -33.2845, -70.7182, 300.0, TRUE),
('Faena Los Aromos', 'Camino Los Aromos 450, Colina, Región Metropolitana', -33.2011, -70.6724, 250.0, TRUE),
('Planta Solar Atacama (Inactiva)', 'Ruta 5 Norte Km 750, Copiapó', -27.3668, -70.3323, 500.0, FALSE);

-- 2. Usuarios (ids 1..8 en este orden)
INSERT INTO trabajadores (
    rut, nombre_completo, correo, password_hash, rol, cargo, area_trabajo,
    tipo_contrato, horas_semanales, sueldo_bruto, sueldo_liquido, faena_id, activo
) VALUES
('14.582.930-K', 'Carlos Mendoza', 'carlos.mendoza@smartvolt.cl', '$2a$10$uP9Gf3vK6y4ksayGSXlQ5OeSnjS2lW1DRvJ2o0JkJEcGwAWYzDTEK', 'ADMINISTRADOR', 'Administrador de Faena', 'Administración', 'INDEFINIDO', 45, 2200000.00, 1845000.00, 2, TRUE),
('18.234.567-8', 'Juan Pérez', 'juan.perez@smartvolt.cl', '$2a$10$uP9Gf3vK6y4ksayGSXlQ5OeSnjS2lW1DRvJ2o0JkJEcGwAWYzDTEK', 'TRABAJADOR', 'Técnico Liniero', 'Mantenimiento Eléctrico', 'INDEFINIDO', 45, 1350000.00, 1150000.00, 2, TRUE),
('19.876.543-2', 'Pedro Gómez', 'pedro.gomez@smartvolt.cl', '$2a$10$uP9Gf3vK6y4ksayGSXlQ5OeSnjS2lW1DRvJ2o0JkJEcGwAWYzDTEK', 'TRABAJADOR', 'Electricista Faena', 'Instalaciones', 'INDEFINIDO', 45, 1200000.00, 1020000.00, 2, TRUE),
('16.432.109-5', 'Roberto Silva', 'roberto.silva@smartvolt.cl', '$2a$10$uP9Gf3vK6y4ksayGSXlQ5OeSnjS2lW1DRvJ2o0JkJEcGwAWYzDTEK', 'TRABAJADOR', 'Operador de Maquinaria', 'Operaciones', 'PLAZO_FIJO', 45, 1150000.00, 980000.00, 2, TRUE),
('17.654.321-0', 'Diego Morales', 'diego.morales@smartvolt.cl', '$2a$10$uP9Gf3vK6y4ksayGSXlQ5OeSnjS2lW1DRvJ2o0JkJEcGwAWYzDTEK', 'TRABAJADOR', 'Prevencionista de Riesgos', 'Seguridad HSEQ', 'INDEFINIDO', 45, 1550000.00, 1350000.00, 2, TRUE),
('20.123.456-7', 'Ana Torres', 'ana.torres@smartvolt.cl', '$2a$10$uP9Gf3vK6y4ksayGSXlQ5OeSnjS2lW1DRvJ2o0JkJEcGwAWYzDTEK', 'SUPERVISOR', 'Supervisora de Obras', 'Supervisión', 'INDEFINIDO', 45, 1800000.00, 1500000.00, 1, TRUE),
('15.987.654-3', 'Luis Castro', 'luis.castro@smartvolt.cl', '$2a$10$uP9Gf3vK6y4ksayGSXlQ5OeSnjS2lW1DRvJ2o0JkJEcGwAWYzDTEK', 'TRABAJADOR', 'Albañil Especializado', 'Obras Civiles', 'POR_OBRA', 45, 950000.00, 810000.00, 1, TRUE),
('13.456.789-1', 'Andrés Morales', 'andres.morales@smartvolt.cl', '$2a$10$uP9Gf3vK6y4ksayGSXlQ5OeSnjS2lW1DRvJ2o0JkJEcGwAWYzDTEK', 'SUPERVISOR', 'Supervisor de obra · SmartVolt', 'Supervisión', 'INDEFINIDO', 45, 1900000.00, 1580000.00, 2, TRUE);

-- 3. Marcas de asistencia (HOY y AYER, relativas a la fecha actual)
INSERT INTO marcas_asistencia (
    id, trabajador_id, tipo_marca, estado_marca, fecha_hora,
    ubicacion_faena, latitud, longitud, precision_metros, es_simulada
) VALUES
-- HOY · Juan Pérez (id 2)
('a1b2c3d4-0001-4000-8000-000000000001', 2, 'ENTRADA', 'VALIDADA', CURRENT_DATE + TIME '08:15:00', 'Faena Subestación Norte', -33.2846, -70.7181, 4.2, FALSE),
-- HOY · Pedro Gómez (id 3)
('b2c3d4e5-0002-4000-8000-000000000001', 3, 'ENTRADA', 'VALIDADA', CURRENT_DATE + TIME '08:28:00', 'Faena Subestación Norte', -33.2844, -70.7180, 8.5, FALSE),
-- HOY · Roberto Silva (id 4): fuera del perímetro, queda PENDIENTE
('c3d4e5f6-0003-4000-8000-000000000001', 4, 'ENTRADA', 'PENDIENTE', CURRENT_DATE + TIME '08:45:00', 'Faena Subestación Norte', -33.2880, -70.7230, 18.0, FALSE),
-- HOY · Andrés Morales (id 8, supervisor)
('d4e5f6a7-0004-4000-8000-000000000001', 8, 'ENTRADA', 'VALIDADA', CURRENT_DATE + TIME '07:55:00', 'Faena Subestación Norte', -33.2845, -70.7182, 3.1, FALSE),
-- HOY · Ana Torres (id 6) en Duoc UC
('e5f6a7b8-0005-4000-8000-000000000001', 6, 'ENTRADA', 'VALIDADA', CURRENT_DATE + TIME '08:00:00', 'Duoc UC - Padre Alonso de Ovalle', -33.4475, -70.6578, 2.5, FALSE),

-- AYER · Juan Pérez, jornada completa
('a1b2c3d4-0001-4000-8000-000000000011', 2, 'ENTRADA', 'VALIDADA', (CURRENT_DATE - 1) + TIME '08:15:00', 'Faena Subestación Norte', -33.2846, -70.7181, 4.2, FALSE),
('a1b2c3d4-0001-4000-8000-000000000012', 2, 'ENTRADA_COLACION', 'VALIDADA', (CURRENT_DATE - 1) + TIME '13:00:00', 'Faena Subestación Norte', -33.2845, -70.7182, 3.8, FALSE),
('a1b2c3d4-0001-4000-8000-000000000013', 2, 'SALIDA_COLACION', 'VALIDADA', (CURRENT_DATE - 1) + TIME '13:45:00', 'Faena Subestación Norte', -33.2845, -70.7180, 5.0, FALSE),
('a1b2c3d4-0001-4000-8000-000000000014', 2, 'SALIDA', 'VALIDADA', (CURRENT_DATE - 1) + TIME '17:30:00', 'Faena Subestación Norte', -33.2847, -70.7183, 6.1, FALSE),
-- AYER · Pedro Gómez
('b2c3d4e5-0002-4000-8000-000000000011', 3, 'ENTRADA', 'VALIDADA', (CURRENT_DATE - 1) + TIME '08:30:00', 'Faena Subestación Norte', -33.2844, -70.7180, 8.5, FALSE),
('b2c3d4e5-0002-4000-8000-000000000012', 3, 'SALIDA', 'VALIDADA', (CURRENT_DATE - 1) + TIME '17:35:00', 'Faena Subestación Norte', -33.2844, -70.7181, 7.9, FALSE);

-- 4. Incidencias de prueba
INSERT INTO incidencias (
    trabajador_id, marca_id, tipo_incidencia, estado_incidencia,
    distancia_metros, precision_metros, observaciones
) VALUES
(4, 'c3d4e5f6-0003-4000-8000-000000000001', 'UBICACION_FUERA_PERIMETRO', 'PENDIENTE', 293, 18,
 'Marca realizada a 293 metros fuera del límite de la faena.'),
(3, NULL, 'MARCA_SIN_VALIDACION', 'PENDIENTE', 0, 5,
 'Olvidó registrar marca de salida del turno anterior.');

-- 5. Avisos de faena
INSERT INTO avisos_faena (faena_id, titulo, mensaje, categoria, autor_nombre) VALUES
(2, 'Alerta de Lluvia Intensa',
 'Por condiciones climáticas, los trabajos en altura quedan suspendidos hasta nuevo aviso.',
 'GENERAL', 'Carlos Mendoza'),
(2, 'Recordatorio Tótem Asistencia',
 'Recuerden validar su marca con el supervisor al ingresar a faena.',
 'ASISTENCIA', 'Carlos Mendoza');

 -- Datos sintéticos para Solicitudes de Corrección
insert into solicitudes_correccion (
   tipo_solicitud,
   estado_solicitud,
   trabajador_id,
   marca_id,
   descripcion,
   solicitado_por,
   motivo_rechazo,
   resolucion
) values
   ( 'OLVIDO_SALIDA',
     'PENDIENTE',
     2,
     null,
     'El trabajador finalizó su turno a las 17:00 y olvidó registrar su salida en el tótem.',
     'Andrés Morales · 3 dic 2026',
     null,
     null ),
   ( 'MARCA_INDEBIDA',
     'PENDIENTE',
     3,
     'b2c3d4e5-0002-4000-8000-000000000001',
     'Se registró una entrada duplicada durante el ingreso a la faena. Se solicita anular la marca duplicada.',
     'Andrés Morales · 3 dic 2026',
     null,
     null ),
   ( 'OLVIDO_SALIDA',
     'APROBADA',
     4,
     null,
     'El trabajador finalizó su turno a las 17:00 y olvidó registrar su salida.',
     'Andrés Morales · 3 dic 2026',
     null,
     'Aprobado por Carlos Mendoza · 3 dic 2026, 17:30' ),
   ( 'OLVIDO_SALIDA',
     'RECHAZADA',
     5,
     null,
     'El trabajador finalizó su turno a las 17:00 y olvidó registrar su salida.',
     'Andrés Morales · 3 dic 2026',
     'No hay antecedentes suficientes para respaldar la salida solicitada.',
     'Rechazado por Carlos Mendoza · 3 dic 2026, 17:30' );