-- =========================================================
-- REFRESH TOKENS (Paso 8)
-- Se guarda solo el hash SHA-256 del token, nunca el token.
-- Idempotente: se puede ejecutar más de una vez (Supabase / docker).
-- =========================================================
CREATE TABLE IF NOT EXISTS refresh_tokens (
    id            BIGSERIAL PRIMARY KEY,
    trabajador_id INT NOT NULL,
    token_hash    VARCHAR(64) NOT NULL UNIQUE,
    familia_id    VARCHAR(36) NOT NULL,   -- agrupa los tokens de una misma sesión (rotación)
    creado_en     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expira_en     TIMESTAMP NOT NULL,
    revocado_en   TIMESTAMP,
    CONSTRAINT fk_refresh_trabajador FOREIGN KEY (trabajador_id)
        REFERENCES trabajadores (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_refresh_familia    ON refresh_tokens (familia_id);
CREATE INDEX IF NOT EXISTS idx_refresh_trabajador ON refresh_tokens (trabajador_id);
CREATE INDEX IF NOT EXISTS idx_refresh_expira     ON refresh_tokens (expira_en);