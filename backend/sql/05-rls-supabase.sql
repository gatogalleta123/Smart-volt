-- =========================================================
-- ROW LEVEL SECURITY (Paso 9.3)
-- Supabase expone el esquema "public" por su API REST (PostgREST) con las claves
-- anon/authenticated. Esta app NO usa esa vía: Android habla solo con la API en Render.
-- Con RLS activo y SIN políticas, esos roles no pueden leer ni escribir nada.
-- El backend conecta con el rol "postgres" (propietario de las tablas, BYPASSRLS),
-- por lo que no se ve afectado. NO usar FORCE ROW LEVEL SECURITY.
-- Idempotente: se puede ejecutar más de una vez. En PostgreSQL local es inofensivo.
-- =========================================================

ALTER TABLE IF EXISTS faenas                ENABLE ROW LEVEL SECURITY;
ALTER TABLE IF EXISTS trabajadores          ENABLE ROW LEVEL SECURITY;
ALTER TABLE IF EXISTS marcas_asistencia     ENABLE ROW LEVEL SECURITY;
ALTER TABLE IF EXISTS incidencias           ENABLE ROW LEVEL SECURITY;
ALTER TABLE IF EXISTS avisos_faena          ENABLE ROW LEVEL SECURITY;
ALTER TABLE IF EXISTS solicitudes_correccion ENABLE ROW LEVEL SECURITY;
ALTER TABLE IF EXISTS refresh_tokens        ENABLE ROW LEVEL SECURITY;
ALTER TABLE IF EXISTS auditoria_eventos     ENABLE ROW LEVEL SECURITY;

-- Defensa en profundidad: además de RLS, se quitan los privilegios a los roles públicos
-- de Supabase (solo si existen) y a las tablas que se creen en el futuro.
DO $$
DECLARE
    rol TEXT;
BEGIN
    FOREACH rol IN ARRAY ARRAY['anon', 'authenticated'] LOOP
        IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = rol) THEN
            EXECUTE format('REVOKE ALL ON ALL TABLES    IN SCHEMA public FROM %I', rol);
            EXECUTE format('REVOKE ALL ON ALL SEQUENCES IN SCHEMA public FROM %I', rol);
            EXECUTE format('ALTER DEFAULT PRIVILEGES IN SCHEMA public REVOKE ALL ON TABLES    FROM %I', rol);
            EXECUTE format('ALTER DEFAULT PRIVILEGES IN SCHEMA public REVOKE ALL ON SEQUENCES FROM %I', rol);
        END IF;
    END LOOP;
END $$;

-- Verificación: todas las tablas deben mostrar rowsecurity = true
SELECT tablename, rowsecurity
FROM pg_tables
WHERE schemaname = 'public'
ORDER BY tablename;