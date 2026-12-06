-- =========================================================
-- AUDITORÍA (Paso 9.2)
-- Registro de eventos de seguridad y de cambios relevantes.
-- Sin FK a trabajadores: el historial se conserva aunque se elimine un usuario.
-- No almacena contraseñas, tokens ni coordenadas.
-- =========================================================
CREATE TABLE IF NOT EXISTS auditoria_eventos (
    id          BIGSERIAL PRIMARY KEY,
    creado_en   TIMESTAMP    NOT NULL,
    tipo_evento VARCHAR(40)  NOT NULL,
    resultado   VARCHAR(10)  NOT NULL,
    actor_id    INT,                    -- trabajador que ejecutó la acción (null si no se pudo identificar)
    actor_rol   VARCHAR(20),
    objetivo    VARCHAR(100),           -- recurso afectado, p. ej. "marca:<uuid>" o "trabajador:5"
    ip          VARCHAR(45),
    detalle     VARCHAR(500),
    CONSTRAINT chk_auditoria_resultado CHECK (resultado IN ('OK', 'FALLO'))
);

CREATE INDEX IF NOT EXISTS idx_auditoria_creado_en ON auditoria_eventos (creado_en DESC);
CREATE INDEX IF NOT EXISTS idx_auditoria_actor     ON auditoria_eventos (actor_id);
CREATE INDEX IF NOT EXISTS idx_auditoria_tipo      ON auditoria_eventos (tipo_evento);

-- Supabase expone las tablas por su API REST: con RLS activo y sin políticas, nadie
-- accede por esa vía. El backend conecta con un rol que no se ve afectado.
ALTER TABLE auditoria_eventos ENABLE ROW LEVEL SECURITY;