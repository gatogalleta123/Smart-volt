-- Migración incremental: la lectura de avisos es personal por usuario.
CREATE TABLE IF NOT EXISTS aviso_lecturas (
    id SERIAL PRIMARY KEY,
    aviso_id INT NOT NULL REFERENCES avisos_faena(id) ON DELETE CASCADE,
    trabajador_id INT NOT NULL REFERENCES trabajadores(id) ON DELETE CASCADE,
    leido_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_aviso_lectura_usuario UNIQUE (aviso_id, trabajador_id)
);
CREATE INDEX IF NOT EXISTS idx_aviso_lecturas_usuario ON aviso_lecturas(trabajador_id, aviso_id);
