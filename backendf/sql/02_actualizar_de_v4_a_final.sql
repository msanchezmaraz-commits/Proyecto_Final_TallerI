-- ============================================================
-- ACTUALIZAR una base de la Presentacion #4 al PROYECTO FINAL (sin perder tus datos)
-- Agrega: columna NIVEL en AREAS, las 8 tablas nuevas, los procesos y su asignacion a menus.
-- No inserta datos de prueba. Se puede ejecutar varias veces.
-- Uso: Query Tool sobre tu base actual y ejecutar este script completo.
-- ============================================================

-- ============================================================
-- PROYECTO FINAL - estructura nueva (8 tablas del PDF + NIVEL en AREAS)
-- Es seguro ejecutarlo mas de una vez (usa IF NOT EXISTS).
-- ============================================================

ALTER TABLE AREAS ADD COLUMN IF NOT EXISTS NIVEL INT NOT NULL DEFAULT 1;

-- 14. TEXTOS: libros, revistas, tesis, etc.
-- (ESTADO se agrega porque la pantalla B-10 maneja Activos / Bajas / Todos)
CREATE TABLE IF NOT EXISTS TEXTOS (
    CODT SERIAL PRIMARY KEY,
    TITULO VARCHAR(150) NOT NULL,
    RESUMEN VARCHAR(1000),
    ISBN VARCHAR(20),
    EDICION INT,
    FECHAPUB DATE,
    ESTADO INT NOT NULL DEFAULT 1,
    CODA INT NOT NULL,
    CODE INT NOT NULL,
    CONSTRAINT FK_TEXTOS_AREA FOREIGN KEY (CODA) REFERENCES AREAS(CODA),
    CONSTRAINT FK_TEXTOS_EDITORIAL FOREIGN KEY (CODE) REFERENCES EDITORIALES(CODE)
);

-- 15. TIPOTEX: relaciona TEXTOS con TIPOS y guarda el nombre del documento digital
CREATE TABLE IF NOT EXISTS TIPOTEX (
    CODT INT NOT NULL,
    CODTIPO INT NOT NULL,
    DOCUM VARCHAR(200),
    PRIMARY KEY (CODT, CODTIPO),
    CONSTRAINT FK_TIPOTEX_TEXTO FOREIGN KEY (CODT) REFERENCES TEXTOS(CODT),
    CONSTRAINT FK_TIPOTEX_TIPO FOREIGN KEY (CODTIPO) REFERENCES TIPOS(CODTIPO)
);

-- 16. ESCRIBEN: relacion muchos a muchos entre AUTORES y TEXTOS
CREATE TABLE IF NOT EXISTS ESCRIBEN (
    CODA INT NOT NULL,
    CODT INT NOT NULL,
    PRIMARY KEY (CODA, CODT),
    CONSTRAINT FK_ESCRIBEN_AUTOR FOREIGN KEY (CODA) REFERENCES AUTORES(CODA),
    CONSTRAINT FK_ESCRIBEN_TEXTO FOREIGN KEY (CODT) REFERENCES TEXTOS(CODT)
);

-- 17. EJEMPLARES: copias fisicas de cada texto (el CODINV se digita a mano)
--     DISPONIBLE: 1 = Libre, 0 = Ocupado (prestado)      ESTADO: 1 = Activo, 0 = Anulado
CREATE TABLE IF NOT EXISTS EJEMPLARES (
    CODINV INT PRIMARY KEY,
    DISPONIBLE INT NOT NULL DEFAULT 1,
    ESTADO INT NOT NULL DEFAULT 1,
    CODT INT NOT NULL,
    PER_RESP VARCHAR(15) NOT NULL,     -- usuario que registro el ejemplar
    PER_ANULA VARCHAR(15),             -- usuario que lo dio de baja
    CONSTRAINT FK_EJEMPLAR_TEXTO FOREIGN KEY (CODT) REFERENCES TEXTOS(CODT),
    CONSTRAINT FK_EJEMPLAR_RESP FOREIGN KEY (PER_RESP) REFERENCES USUARIOS(LOGIN),
    CONSTRAINT FK_EJEMPLAR_ANULA FOREIGN KEY (PER_ANULA) REFERENCES USUARIOS(LOGIN)
);

-- 18. MPRESTAMO: cabecera del prestamo.  TIPOPRES: 1 = Domicilio, 2 = En sala.  ESTADO: 1 = Activo, 0 = Anulado
--     CI = estudiante que se lleva el libro (DATOS) / LOGIN = usuario que registra el prestamo
CREATE TABLE IF NOT EXISTS MPRESTAMO (
    CODP SERIAL PRIMARY KEY,
    FECHA DATE NOT NULL,
    FINI DATE NOT NULL,
    FFIN DATE NOT NULL,
    TIPOPRES INT NOT NULL,
    ESTADO INT NOT NULL DEFAULT 1,
    CI VARCHAR(15) NOT NULL,
    LOGIN VARCHAR(15) NOT NULL,
    CONSTRAINT FK_MPRESTAMO_DATOS FOREIGN KEY (CI) REFERENCES DATOS(CI),
    CONSTRAINT FK_MPRESTAMO_USUARIO FOREIGN KEY (LOGIN) REFERENCES USUARIOS(LOGIN)
);

-- 19. DPRESTAMO: detalle del prestamo.  ESTADO: 1 = Prestado, 0 = Devuelto
CREATE TABLE IF NOT EXISTS DPRESTAMO (
    CODP INT NOT NULL,
    CODINV INT NOT NULL,
    ESTADO INT NOT NULL DEFAULT 1,
    PRIMARY KEY (CODP, CODINV),
    CONSTRAINT FK_DPRESTAMO_PRESTAMO FOREIGN KEY (CODP) REFERENCES MPRESTAMO(CODP),
    CONSTRAINT FK_DPRESTAMO_EJEMPLAR FOREIGN KEY (CODINV) REFERENCES EJEMPLARES(CODINV) ON UPDATE CASCADE
);

-- 20. MDEVOL: cabecera de la devolucion.  ESTADO: 1 = Activo, 0 = Anulado
CREATE TABLE IF NOT EXISTS MDEVOL (
    CODD SERIAL PRIMARY KEY,
    FECHA DATE NOT NULL,
    ESTADO INT NOT NULL DEFAULT 1,
    LOGIN VARCHAR(15) NOT NULL,
    CODP INT NOT NULL,
    CONSTRAINT FK_MDEVOL_USUARIO FOREIGN KEY (LOGIN) REFERENCES USUARIOS(LOGIN),
    CONSTRAINT FK_MDEVOL_PRESTAMO FOREIGN KEY (CODP) REFERENCES MPRESTAMO(CODP)
);

-- 21. DDEVOL: detalle de la devolucion
CREATE TABLE IF NOT EXISTS DDEVOL (
    CODD INT NOT NULL,
    CODINV INT NOT NULL,
    PRIMARY KEY (CODD, CODINV),
    CONSTRAINT FK_DDEVOL_DEVOL FOREIGN KEY (CODD) REFERENCES MDEVOL(CODD),
    CONSTRAINT FK_DDEVOL_EJEMPLAR FOREIGN KEY (CODINV) REFERENCES EJEMPLARES(CODINV) ON UPDATE CASCADE
);

-- ------------------------------------------------------------
-- Procesos (opciones del menu) de las pantallas nuevas
-- ------------------------------------------------------------
INSERT INTO PROCESOS (NOMBRE, ENLACE)
SELECT v.n, v.e
FROM (VALUES
    ('Textos',               '/textos'),
    ('Ejemplares',           '/ejemplares'),
    ('Prestamos',            '/prestamos'),
    ('Devoluciones',         '/devoluciones'),
    ('Anular Devoluciones',  '/anular-devoluciones'),
    ('Asignar Procesos',     '/asignar-procesos'),
    ('Asignar Menus',        '/asignar-menus'),
    ('Asignar Roles',        '/asignar-roles')
) AS v(n, e)
WHERE NOT EXISTS (SELECT 1 FROM PROCESOS p WHERE p.ENLACE = v.e);

-- Menu "Biblioteca": textos, ejemplares, prestamos, devoluciones, anulacion
INSERT INTO MEPRO (CODM, CODP)
SELECT m.CODM, p.CODP FROM MENUS m, PROCESOS p
WHERE m.NOMBRE = 'Biblioteca'
  AND p.ENLACE IN ('/textos', '/ejemplares', '/prestamos', '/devoluciones', '/anular-devoluciones')
ON CONFLICT DO NOTHING;

-- Menu "Sistema": asignaciones (procesos->menu, menus->rol, roles->usuario)
INSERT INTO MEPRO (CODM, CODP)
SELECT m.CODM, p.CODP FROM MENUS m, PROCESOS p
WHERE m.NOMBRE = 'Sistema'
  AND p.ENLACE IN ('/asignar-procesos', '/asignar-menus', '/asignar-roles')
ON CONFLICT DO NOTHING;
