-- =========================================================
-- INSERCIÓN DE DATOS SINTÉTICOS DE PRUEBA
-- =========================================================

-- 1. Faenas / Obras de prueba
INSERT INTO faenas (nombre, direccion, lat_centro, lon_centro, radio_metros, activa) VALUES
('Duoc UC - Padre Alonso de Ovalle', 'Padre Alonso de Ovalle 1586, Santiago', -33.4475, -70.6578, 150.0, TRUE),
('Faena Subestación Norte', 'Av. La Montaña 1200, Lampa, Región Metropolitana', -33.2845, -70.7182, 300.0, TRUE),
('Faena Los Aromos', 'Camino Los Aromos 450, Colina, Región Metropolitana', -33.2011, -70.6724, 250.0, TRUE),
('Planta Solar Atacama (Inactiva)', 'Ruta 5 Norte Km 750, Copiapó', -27.3668, -70.3323, 500.0, FALSE);

-- 2. Trabajadores y Administradores (Contraseñas con hash BCrypt "SmartVolt@2026")
INSERT INTO trabajadores (
    rut, nombre_completo, correo, password_hash, cargo, area_trabajo,
    tipo_contrato, horas_semanales, sueldo_bruto, sueldo_liquido, faena_id, activo
) VALUES
-- Administrador de Faena
('14.582.930-K', 'Carlos Mendoza', 'carlos.mendoza@smartvolt.cl', '$2a$10$dCZppf07IAmZJzAnDmS2Ou0X0/T8QqfK/M6UBU9KV1ygbcItPuQam', 'Administrador de Faena', 'Administración', 'INDEFINIDO', 45, 2200000.00, 1845000.00, 2, TRUE),

-- Operarios de la Subestación Norte
('18.234.567-8', 'Juan Pérez', 'juan.perez@smartvolt.cl', '$2a$10$dCZppf07IAmZJzAnDmS2Ou0X0/T8QqfK/M6UBU9KV1ygbcItPuQam', 'Técnico Liniero', 'Mantenimiento Eléctrico', 'INDEFINIDO', 45, 1350000.00, 1150000.00, 2, TRUE),
('19.876.543-2', 'Pedro Gómez', 'pedro.gomez@smartvolt.cl', '$2a$10$dCZppf07IAmZJzAnDmS2Ou0X0/T8QqfK/M6UBU9KV1ygbcItPuQam', 'Electricista Faena', 'Instalaciones', 'INDEFINIDO', 45, 1200000.00, 1020000.00, 2, TRUE),
('16.432.109-5', 'Roberto Silva', 'roberto.silva@smartvolt.cl', '$2a$10$dCZppf07IAmZJzAnDmS2Ou0X0/T8QqfK/M6UBU9KV1ygbcItPuQam', 'Operador de Maquinaria', 'Operaciones', 'PLAZO_FIJO', 45, 1150000.00, 980000.00, 2, TRUE),
('17.654.321-0', 'Diego Morales', 'diego.morales@smartvolt.cl', '$2a$10$dCZppf07IAmZJzAnDmS2Ou0X0/T8QqfK/M6UBU9KV1ygbcItPuQam', 'Prevencionista de Riesgos', 'Seguridad HSEQ', 'INDEFINIDO', 45, 1550000.00, 1350000.00, 2, TRUE),

-- Operarios en Duoc UC Ovalle
('20.123.456-7', 'Ana Torres', 'ana.torres@smartvolt.cl', '$2a$10$dCZppf07IAmZJzAnDmS2Ou0X0/T8QqfK/M6UBU9KV1ygbcItPuQam', 'Supervisora de Obras', 'Supervisión', 'INDEFINIDO', 45, 1800000.00, 1500000.00, 1, TRUE),
('15.987.654-3', 'Luis Castro', 'luis.castro@smartvolt.cl', '$2a$10$dCZppf07IAmZJzAnDmS2Ou0X0/T8QqfK/M6UBU9KV1ygbcItPuQam', 'Albañil Especializado', 'Obras Civiles', 'POR_OBRA', 45, 950000.00, 810000.00, 1, TRUE);

-- 3. Historial de Marcas de Asistencia Sincronizadas
INSERT INTO marcas_asistencia (
    id, trabajador_id, tipo_marca, estado_marca, fecha_hora,
    ubicacion_faena, latitud, longitud, precision_metros, es_simulada
) VALUES
-- Marcas de Juan Pérez (ID = 2)
('a1b2c3d4-0001-4000-8000-000000000001', 2, 'ENTRADA', 'VALIDADA', '2026-10-23 08:15:00', 'Faena Subestación Norte', -33.2846, -70.7181, 4.2, FALSE),
('a1b2c3d4-0001-4000-8000-000000000002', 2, 'ENTRADA_COLACION', 'VALIDADA', '2026-10-23 13:00:00', 'Faena Subestación Norte', -33.2845, -70.7182, 3.8, FALSE),
('a1b2c3d4-0001-4000-8000-000000000003', 2, 'SALIDA_COLACION', 'VALIDADA', '2026-10-23 13:45:00', 'Faena Subestación Norte', -33.2845, -70.7180, 5.0, FALSE),
('a1b2c3d4-0001-4000-8000-000000000004', 2, 'SALIDA', 'VALIDADA', '2026-10-23 17:30:00', 'Faena Subestación Norte', -33.2847, -70.7183, 6.1, FALSE),

-- Marcas de Pedro Gómez (ID = 3)
('b2c3d4e5-0002-4000-8000-000000000001', 3, 'ENTRADA', 'VALIDADA', '2026-10-23 08:28:00', 'Faena Subestación Norte', -33.2844, -70.7180, 8.5, FALSE),

-- Marca PENDIENTE de revisión de Roberto Silva (ID = 4)
('c3d4e5f6-0003-4000-8000-000000000001', 4, 'ENTRADA', 'PENDIENTE', '2026-10-23 08:45:00', 'Faena Subestación Norte', -33.2850, -70.7190, 18.0, FALSE),

-- Marcas de Ana Torres en Duoc UC (ID = 6)
('d4e5f6a7-0004-4000-8000-000000000001', 6, 'ENTRADA', 'VALIDADA', '2026-10-23 08:00:00', 'Duoc UC - Padre Alonso de Ovalle', -33.4475, -70.6578, 2.5, FALSE);


-- Inserts para Incidencias de Prueba
insert into incidencias (
   trabajador_id,
   marca_id,
   tipo_incidencia,
   estado_incidencia,
   distancia_metros,
   precision_metros,
   observaciones
) values
   ( 4,
     'c3d4e5f6-0003-4000-8000-000000000001',
     'UBICACION_FUERA_PERIMETRO',
     'PENDIENTE',
     420,
     18,
     'Marcaje realizado a 420 metros del centro de la faena.' ),
   ( 3,
     null,
     'MARCA_SIN_VALIDACION',
     'PENDIENTE',
     0,
     5,
     'Olvidó registrar marca de salida del turno anterior.' );

-- Inserts para Avisos de Faena
insert into avisos_faena (
   faena_id,
   titulo,
   mensaje,
   categoria,
   autor_nombre
) values
   ( 2,
     'Alerta de Lluvia Intensa',
     'Por condiciones climáticas, los trabajos en altura quedan suspendidos hasta nuevo aviso.',
     'GENERAL',
     'Carlos Mendoza' ),
   ( 2,
     'Recordatorio Tótem Asistencia',
     'Recuerden validar su marca con el supervisor al ingresar a faena.',
     'ASISTENCIA',
     'Carlos Mendoza' );