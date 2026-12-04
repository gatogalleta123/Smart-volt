-- =========================================================
-- SISTEMA CONTROL DE ASISTENCIA EN FAENA - SMARTVOLT
-- Script DDL para PostgreSQL
-- =========================================================

-- 1. Creación de la Base de Datos (ejecutar por separado si es necesario)
-- CREATE DATABASE smartvolt;
-- \c smartvolt;

-- 2. Eliminación de tablas en orden jerárquico inverso
DROP TABLE IF EXISTS marcas_asistencia CASCADE;
DROP TABLE IF EXISTS trabajadores CASCADE;
DROP TABLE IF EXISTS faenas CASCADE;

-- =========================================================
-- TABLA: FAENAS / OBRAS
-- Representa los perímetros y ubicaciones geográficas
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
-- TABLA: TRABAJADORES Y ADMINISTRADORES
-- Almacena los perfiles de operarios y administradores
-- =========================================================
CREATE TABLE trabajadores (
    id SERIAL PRIMARY KEY,
    rut VARCHAR(12) NOT NULL UNIQUE,
    nombre_completo VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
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
        CHECK (correo LIKE '%@%.%')
);

-- =========================================================
-- TABLA: MARCAS DE ASISTENCIA
-- Almacena los registros sincronizados desde Android (Room)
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
create table incidencias (
   id                serial primary key,
   trabajador_id     int not null,
   marca_id          varchar(36),
   tipo_incidencia   varchar(40) not null,
   estado_incidencia varchar(20) not null default 'PENDIENTE',
   distancia_metros  int,
   precision_metros  int,
   observaciones     text,
   resuelto_por      varchar(100),
   fecha_resolucion  timestamp,
   creado_en         timestamp not null default current_timestamp,
   constraint fk_incidencia_trabajador foreign key ( trabajador_id )
      references trabajadores ( id )
         on delete cascade,
   constraint fk_incidencia_marca foreign key ( marca_id )
      references marcas_asistencia ( id )
         on delete set null
);

-- =========================================================
-- TABLA: AVISOS Y COMUNICADOS DE FAENA
-- =========================================================
create table avisos_faena (
   id           serial primary key,
   faena_id     int not null,
   titulo       varchar(150) not null,
   mensaje      text not null,
   categoria    varchar(30) not null,
   autor_nombre varchar(100) not null,
   leido        boolean not null default false,
   creado_en    timestamp not null default current_timestamp,
   constraint fk_aviso_faena foreign key ( faena_id )
      references faenas ( id )
         on delete cascade
);

create index idx_incidencias_faena_estado on
   incidencias (
      trabajador_id,
      estado_incidencia
   );
create index idx_avisos_faena on
   avisos_faena (
      faena_id
   );

-- =========================================================
-- ÍNDICES DE RENDIMIENTO PARA CONSULTAS Y FILTROS
-- =========================================================
CREATE INDEX idx_trabajadores_faena ON trabajadores(faena_id);
CREATE INDEX idx_trabajadores_rut ON trabajadores(rut);
CREATE INDEX idx_marcas_trabajador ON marcas_asistencia(trabajador_id);
CREATE INDEX idx_marcas_fecha_hora ON marcas_asistencia(fecha_hora DESC);
CREATE INDEX idx_marcas_estado ON marcas_asistencia(estado_marca);