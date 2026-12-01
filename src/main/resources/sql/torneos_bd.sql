
-- =============================================
-- BASE DE DATOS: SISTEMA DE TORNEOS DEPORTIVOS
-- =============================================

-- ADVERTENCIA: elimina la base anterior si existe.
DROP DATABASE IF EXISTS torneos_bd;

CREATE DATABASE torneos_bd
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE torneos_bd;


-- =============================================
-- 1. TABLA USUARIO
-- =============================================

CREATE TABLE usuario (
                         id_usuario INT AUTO_INCREMENT PRIMARY KEY,
                         nombre VARCHAR(100) NOT NULL,
                         correo VARCHAR(100) NOT NULL UNIQUE,
                         contrasena VARCHAR(255) NOT NULL
);


-- =============================================
-- 2. TABLA EQUIPO
-- =============================================

CREATE TABLE equipo (
                        id_equipo INT AUTO_INCREMENT PRIMARY KEY,
                        nombre VARCHAR(100) NOT NULL,
                        ciudad VARCHAR(100) NOT NULL,
                        entrenador VARCHAR(100) NOT NULL
);


-- =============================================
-- 3. TABLA JUGADOR
-- =============================================

CREATE TABLE jugador (
                         id_jugador INT AUTO_INCREMENT PRIMARY KEY,
                         id_equipo INT NOT NULL,
                         nombre VARCHAR(100) NOT NULL,
                         numero_camiseta INT NOT NULL,
                         posicion VARCHAR(50) NOT NULL,
                         FOREIGN KEY (id_equipo) REFERENCES equipo(id_equipo)
);


-- =============================================
-- 4. TABLA TORNEO
-- =============================================

CREATE TABLE torneo (
                        id_torneo INT AUTO_INCREMENT PRIMARY KEY,
                        nombre VARCHAR(100) NOT NULL,
                        fecha_inicio DATE NOT NULL,
                        fecha_fin DATE NOT NULL,
                        formato VARCHAR(50) NOT NULL,
                        estado VARCHAR(30) NOT NULL
);


-- =============================================
-- 5. TABLA TORNEO_EQUIPO
-- =============================================

CREATE TABLE torneo_equipo (
                               id_torneo_equipo INT AUTO_INCREMENT PRIMARY KEY,
                               id_torneo INT NOT NULL,
                               id_equipo INT NOT NULL,
                               FOREIGN KEY (id_torneo) REFERENCES torneo(id_torneo),
                               FOREIGN KEY (id_equipo) REFERENCES equipo(id_equipo),
                               UNIQUE (id_torneo, id_equipo)
);


-- =============================================
-- 6. TABLA JORNADA
-- =============================================

CREATE TABLE jornada (
                         id_jornada INT AUTO_INCREMENT PRIMARY KEY,
                         id_torneo INT NOT NULL,
                         numero INT NOT NULL,
                         fecha DATE NOT NULL,
                         FOREIGN KEY (id_torneo) REFERENCES torneo(id_torneo),
                         UNIQUE (id_torneo, numero)
);


-- =============================================
-- 7. TABLA PARTIDO
-- =============================================

CREATE TABLE partido (
                         id_partido INT AUTO_INCREMENT PRIMARY KEY,
                         id_jornada INT NOT NULL,
                         id_equipo_local INT NOT NULL,
                         id_equipo_visitante INT NOT NULL,
                         fecha DATE NOT NULL,
                         hora TIME NOT NULL,
                         estado VARCHAR(30) NOT NULL,
                         FOREIGN KEY (id_jornada) REFERENCES jornada(id_jornada),
                         FOREIGN KEY (id_equipo_local) REFERENCES equipo(id_equipo),
                         FOREIGN KEY (id_equipo_visitante) REFERENCES equipo(id_equipo),
                         CHECK (id_equipo_local <> id_equipo_visitante)
);


-- =============================================
-- 8. TABLA RESULTADO
-- =============================================

CREATE TABLE resultado (
                           id_resultado INT AUTO_INCREMENT PRIMARY KEY,
                           id_partido INT NOT NULL UNIQUE,
                           goles_local INT NOT NULL,
                           goles_visitante INT NOT NULL,
                           fecha_registro DATETIME NOT NULL,
                           FOREIGN KEY (id_partido) REFERENCES partido(id_partido),
                           CHECK (goles_local >= 0),
                           CHECK (goles_visitante >= 0)
);


-- =============================================
-- DATOS INICIALES
-- =============================================

-- ADMINISTRADOR
-- Contraseña: admin123

INSERT INTO usuario (nombre, correo, contrasena)
VALUES (
           'Administrador',
           'admin@torneos.com',
           SHA1('admin123')
       );


-- EQUIPOS

INSERT INTO equipo (nombre, ciudad, entrenador)
VALUES
    ('Real Madrid', 'Madrid', 'Álvaro Arbeloa'),
    ('FC Barcelona', 'Barcelona', 'Hansi Flick'),
    ('Manchester City', 'Manchester', 'Pep Guardiola'),
    ('Bayern Múnich', 'Múnich', 'Vincent Kompany');


-- JUGADORES

INSERT INTO jugador (
    id_equipo, nombre, numero_camiseta, posicion
)
VALUES
    (1, 'Kylian Mbappé', 10, 'Delantero'),
    (1, 'Vinícius Júnior', 7, 'Delantero'),
    (1, 'Jude Bellingham', 5, 'Centrocampista'),

    (2, 'Lamine Yamal', 10, 'Delantero'),
    (2, 'Pedri', 8, 'Centrocampista'),
    (2, 'Robert Lewandowski', 9, 'Delantero'),

    (3, 'Erling Haaland', 9, 'Delantero'),
    (3, 'Phil Foden', 47, 'Centrocampista'),
    (3, 'Rodri', 16, 'Centrocampista'),

    (4, 'Harry Kane', 9, 'Delantero'),
    (4, 'Jamal Musiala', 10, 'Centrocampista'),
    (4, 'Joshua Kimmich', 6, 'Centrocampista');


-- TORNEO DE PRUEBA

INSERT INTO torneo (
    nombre, fecha_inicio, fecha_fin, formato, estado
)
VALUES (
           'UEFA Champions League - Torneo de prueba',
           '2026-12-01',
           '2026-12-31',
           'Liga',
           'Finalizado'
       );


-- INSCRIPCIÓN DE EQUIPOS

INSERT INTO torneo_equipo (id_torneo, id_equipo)
SELECT t.id_torneo, e.id_equipo
FROM torneo t
         CROSS JOIN equipo e
WHERE t.nombre = 'UEFA Champions League - Torneo de prueba';


-- JORNADAS

INSERT INTO jornada (id_torneo, numero, fecha)
SELECT id_torneo, 1, '2026-12-05'
FROM torneo
WHERE nombre = 'UEFA Champions League - Torneo de prueba';

INSERT INTO jornada (id_torneo, numero, fecha)
SELECT id_torneo, 2, '2026-12-12'
FROM torneo
WHERE nombre = 'UEFA Champions League - Torneo de prueba';

INSERT INTO jornada (id_torneo, numero, fecha)
SELECT id_torneo, 3, '2026-12-19'
FROM torneo
WHERE nombre = 'UEFA Champions League - Torneo de prueba';


-- PARTIDOS
-- Cada equipo se enfrenta una vez a los otros tres.

INSERT INTO partido (
    id_jornada,
    id_equipo_local,
    id_equipo_visitante,
    fecha,
    hora,
    estado
)
SELECT
    j.id_jornada,
    el.id_equipo,
    ev.id_equipo,
    j.fecha,
    '20:00:00',
    'Finalizado'
FROM jornada j
         INNER JOIN torneo t ON j.id_torneo = t.id_torneo
         INNER JOIN (
    SELECT 1 AS numero, 'Real Madrid' AS local, 'Bayern Múnich' AS visitante
    UNION ALL
    SELECT 1, 'FC Barcelona', 'Manchester City'
    UNION ALL
    SELECT 2, 'Real Madrid', 'Manchester City'
    UNION ALL
    SELECT 2, 'Bayern Múnich', 'FC Barcelona'
    UNION ALL
    SELECT 3, 'Real Madrid', 'FC Barcelona'
    UNION ALL
    SELECT 3, 'Manchester City', 'Bayern Múnich'
) AS enfrentamientos ON j.numero = enfrentamientos.numero
         INNER JOIN equipo el ON el.nombre = enfrentamientos.local
         INNER JOIN equipo ev ON ev.nombre = enfrentamientos.visitante
WHERE t.nombre = 'UEFA Champions League - Torneo de prueba';


-- RESULTADOS DE PRUEBA

INSERT INTO resultado (
    id_partido,
    goles_local,
    goles_visitante,
    fecha_registro
)
SELECT
    p.id_partido,
    CASE
        WHEN el.nombre = 'Real Madrid' THEN 2
        ELSE 1
        END,
    CASE
        WHEN ev.nombre = 'Bayern Múnich' THEN 1
        ELSE 0
        END,
    NOW()
FROM partido p
         INNER JOIN jornada j ON p.id_jornada = j.id_jornada
         INNER JOIN torneo t ON j.id_torneo = t.id_torneo
         INNER JOIN equipo el ON p.id_equipo_local = el.id_equipo
         INNER JOIN equipo ev ON p.id_equipo_visitante = ev.id_equipo
WHERE t.nombre = 'UEFA Champions League - Torneo de prueba';

-- =============================================
-- FIN DEL SCRIPT
-- =============================================
