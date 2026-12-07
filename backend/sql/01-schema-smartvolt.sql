-- =========================================================
-- SCRIPT DESTRUCTIVO: SOLO PARA DESARROLLO LOCAL (docker).
-- Borra y recrea las tablas principales. NO lo ejecutes en Supabase de producción
-- con datos reales: usa scripts de migración incrementales.
-- =========================================================

-- 1. Eliminación de tablas en orden jerárquico inverso.
--    Se incluyen solicitudes_correccion y refresh_tokens: antes quedaban fuera, y al
--    borrar "trabajadores ... CASCADE" se perdía su clave foránea sin poder recrearla
--    (03-refresh-tokens usa IF NOT EXISTS) o el CREATE de solicitudes fallaba al repetir el script.
--    auditoria_eventos no se borra a propósito: no tiene FK y conserva el historial.
DROP TABLE IF EXISTS refresh_tokens CASCADE;
DROP TABLE IF EXISTS solicitudes_correccion CASCADE;
DROP TABLE IF EXISTS aviso_lecturas CASCADE;
DROP TABLE IF EXISTS avisos_faena CASCADE;
DROP TABLE IF EXISTS incidencias CASCADE;
DROP TABLE IF EXISTS marcas_asistencia CASCADE;
DROP TABLE IF EXISTS trabajadores CASCADE;
DROP TABLE IF EXISTS faenas CASCADE;

-- =========================================================
-- TABLA: FAENAS / OBRAS
-- =========================================================
CREATE TABLE faenas (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    direccion VARCHAR(200) NOT NULL,
    lat_centro DOUBLE PRECISION NOT NULL,
    lon_centro DOUBLE PRECISION NOT NULL,
    radio_metros DOUBLE PRECISION NOT NULL CHECK (radio_metros > 0),
    activa BOOLEAN NOT NULL DEFAULT TRUE
);

-- =========================================================
-- TABLA: TRABAJADORES, SUPERVISORES Y ADMINISTRADORES
-- =========================================================
CREATE TABLE trabajadores (
    id SERIAL PRIMARY KEY,
    rut VARCHAR(12) NOT NULL UNIQUE,
    nombre_completo VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL DEFAULT 'TRABAJADOR',
    cargo VARCHAR(60) NOT NULL,
    area_trabajo VARCHAR(60),
    tipo_contrato VARCHAR(50) DEFAULT 'INDEFINIDO',
    horas_semanales INT DEFAULT 45 CHECK (horas_semanales > 0),
    sueldo_bruto NUMERIC(12,2) CHECK (sueldo_bruto >= 0),
    sueldo_liquido NUMERIC(12,2) CHECK (sueldo_liquido >= 0),
    faena_id INT NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_trabajador_faena
        FOREIGN KEY (faena_id)
        REFERENCES faenas(id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_correo_formato
        CHECK (correo LIKE '%@%.%'),

    CONSTRAINT chk_rol_usuario
        CHECK (rol IN ('TRABAJADOR', 'SUPERVISOR', 'ADMINISTRADOR'))
);

-- =========================================================
-- TABLA: MARCAS DE ASISTENCIA
-- =========================================================
CREATE TABLE marcas_asistencia (
    id VARCHAR(36) PRIMARY KEY, -- Conserva el UUID generado en la app móvil
    trabajador_id INT NOT NULL,
    tipo_marca VARCHAR(30) NOT NULL,
    estado_marca VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    fecha_hora TIMESTAMP NOT NULL,
    ubicacion_faena VARCHAR(150) NOT NULL,
    latitud DOUBLE PRECISION,
    longitud DOUBLE PRECISION,
    precision_metros REAL,
    es_simulada BOOLEAN DEFAULT FALSE,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_marca_trabajador
        FOREIGN KEY (trabajador_id)
        REFERENCES trabajadores(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_tipo_marca CHECK (
        tipo_marca IN (
            'ENTRADA',
            'SALIDA',
            'ENTRADA_COLACION',
            'SALIDA_COLACION',
            'ENTRADA_HORAS_EXTRA',
            'SALIDA_HORAS_EXTRA'
        )
    ),

    CONSTRAINT chk_estado_marca CHECK (
        estado_marca IN ('VALIDADA', 'PENDIENTE')
    )
);

-- =========================================================
-- TABLA: INCIDENCIAS DE ASISTENCIA
-- =========================================================
CREATE TABLE incidencias (
    id                SERIAL PRIMARY KEY,
    trabajador_id     INT NOT NULL,
    marca_id          VARCHAR(36),
    tipo_incidencia   VARCHAR(40) NOT NULL,
    estado_incidencia VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    distancia_metros  INT,
    precision_metros  INT,
    observaciones     TEXT,
    resuelto_por      VARCHAR(100),
    fecha_resolucion  TIMESTAMP,
    creado_en         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_incidencia_trabajador FOREIGN KEY (trabajador_id)
        REFERENCES trabajadores (id) ON DELETE CASCADE,
    CONSTRAINT fk_incidencia_marca FOREIGN KEY (marca_id)
        REFERENCES marcas_asistencia (id) ON DELETE SET NULL
);

-- =========================================================
-- TABLA: AVISOS Y COMUNICADOS DE FAENA
-- =========================================================
CREATE TABLE avisos_faena (
    id           SERIAL PRIMARY KEY,
    faena_id     INT NOT NULL,
    titulo       VARCHAR(150) NOT NULL,
    mensaje      TEXT NOT NULL,
    categoria    VARCHAR(30) NOT NULL,
    autor_nombre VARCHAR(100) NOT NULL,
    leido        BOOLEAN NOT NULL DEFAULT FALSE,
    creado_en    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_aviso_faena FOREIGN KEY (faena_id)
        REFERENCES faenas (id) ON DELETE CASCADE
);

-- La lectura pertenece a cada usuario, no al aviso completo.
CREATE TABLE aviso_lecturas (
    id SERIAL PRIMARY KEY,
    aviso_id INT NOT NULL REFERENCES avisos_faena(id) ON DELETE CASCADE,
    trabajador_id INT NOT NULL REFERENCES trabajadores(id) ON DELETE CASCADE,
    leido_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_aviso_lectura_usuario UNIQUE (aviso_id, trabajador_id)
);

-- =========================================================
-- TABLA: SOLICITUDES DE CORRECCIÓN (ADMINISTRADOR)
-- =========================================================
create table solicitudes_correccion (
   id               serial primary key,
   tipo_solicitud   varchar(30) not null,
   estado_solicitud varchar(20) not null default 'PENDIENTE',
   trabajador_id    int not null,
   marca_id         varchar(36),
   descripcion      text not null,
   solicitado_por   varchar(120) not null,
   motivo_rechazo   text,
   resolucion       text,
   creado_en        timestamp not null default current_timestamp,
   constraint fk_solicitud_trabajador foreign key ( trabajador_id )
      references trabajadores ( id )
         on delete cascade,
   constraint fk_solicitud_marca foreign key ( marca_id )
      references marcas_asistencia ( id )
         on delete set null,
   constraint chk_tipo_solicitud check ( tipo_solicitud in ( 'OLVIDO_SALIDA',
                                                             'MARCA_INDEBIDA' ) ),
   constraint chk_estado_solicitud
      check ( estado_solicitud in ( 'PENDIENTE',
                                    'APROBADA',
                                    'RECHAZADA' ) )
);

-- =========================================================
-- ÍNDICES DE RENDIMIENTO
-- =========================================================
CREATE INDEX idx_incidencias_trabajador_estado ON incidencias (trabajador_id, estado_incidencia);
CREATE INDEX idx_avisos_faena ON avisos_faena (faena_id);
CREATE INDEX idx_aviso_lecturas_usuario ON aviso_lecturas(trabajador_id, aviso_id);
CREATE INDEX idx_trabajadores_faena ON trabajadores(faena_id);
CREATE INDEX idx_trabajadores_rut ON trabajadores(rut);
CREATE INDEX idx_marcas_trabajador ON marcas_asistencia(trabajador_id);
CREATE INDEX idx_marcas_fecha_hora ON marcas_asistencia(fecha_hora DESC);
CREATE INDEX idx_marcas_estado ON marcas_asistencia(estado_marca);
create INDEX idx_solicitudes_trabajador_estado on
   solicitudes_correccion (
      trabajador_id,
      estado_solicitud
   );
