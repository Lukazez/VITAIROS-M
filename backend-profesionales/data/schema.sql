-- Esquema de referencia/instalación de la base profesionales.sqlite.
-- El microservicio también crea estas tablas con Hibernate al iniciar.
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS profesionales (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre VARCHAR(90) NOT NULL,
    especialidad VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS profesional_horarios (
    profesional_id INTEGER NOT NULL,
    hora VARCHAR(5) NOT NULL,
    posicion INTEGER NOT NULL,
    PRIMARY KEY (profesional_id, posicion),
    FOREIGN KEY (profesional_id) REFERENCES profesionales(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS citas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id INTEGER NOT NULL,
    usuario_nombre VARCHAR(90) NOT NULL,
    usuario_correo VARCHAR(150) NOT NULL,
    profesional_id INTEGER NOT NULL,
    profesional VARCHAR(90) NOT NULL,
    especialidad VARCHAR(100) NOT NULL,
    fecha VARCHAR(10) NOT NULL,
    hora VARCHAR(5) NOT NULL,
    motivo VARCHAR(300) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'AGENDADA',
    CONSTRAINT uk_cita_profesional_fecha_hora UNIQUE (profesional_id, fecha, hora)
);
