-- ============================================================
-- Sistema de Control e Inventario Bibliotecario - PROYECTO FINAL (Taller I, UAJMS 2026)
-- Script COMPLETO e independiente: crea las 22 tablas del PDF desde cero y carga datos de prueba.
--
-- Como usarlo:
--   1. En pgAdmin crea una base de datos NUEVA llamada:  bibliotecafinal
--   2. Abre el Query Tool sobre esa base y pega este script COMPLETO (F5)
--   3. Arranca el backend: al iniciar deja listos los passwords (admin123 / alumno123)
-- ============================================================

-- 1. PERSONAS: datos generales de administrativos y publico
CREATE TABLE PERSONAS (
    CODPER SERIAL PRIMARY KEY,
    NOMBRE VARCHAR(60) NOT NULL,
    AP VARCHAR(40),
    AM VARCHAR(40),
    GENERO CHAR(1) NOT NULL,          -- F = Femenino, M = Masculino
    ESTADO INT NOT NULL DEFAULT 1,    -- 1 = Activo, 0 = Anulado
    TIPOPER CHAR(1) NOT NULL,         -- A = Administrativo, P = Publico
    FOTO VARCHAR(40)                  -- nombre del archivo de la foto en la carpeta backend/fotos (ej: 1.webp = <CODPER>.<ext>); NULL = foto por defecto
);

-- 2. DATOS: la cedula de identidad de cada persona (tabla aparte, 1 a 1 con PERSONAS)
CREATE TABLE DATOS (
    CI VARCHAR(15) PRIMARY KEY,
    CODPER INT NOT NULL,
    CONSTRAINT FK_DATOS_PERSONA FOREIGN KEY (CODPER) REFERENCES PERSONAS(CODPER)
);

-- 2.1 TELEFONOS: una persona puede tener varios numeros (nuevo en Presentacion #3)
CREATE TABLE TELEFONOS (
    CODPER INT NOT NULL,
    NUMERO VARCHAR(20) NOT NULL,
    PRIMARY KEY (CODPER, NUMERO),
    CONSTRAINT FK_TELEFONO_PERSONA FOREIGN KEY (CODPER) REFERENCES PERSONAS(CODPER)
);

-- 3. USUARIOS: credenciales de acceso al sistema
CREATE TABLE USUARIOS (
    LOGIN VARCHAR(15) PRIMARY KEY,
    PASSWD VARCHAR(200) NOT NULL,     -- Encriptado con BCrypt
    ESTADO INT NOT NULL DEFAULT 1,
    CODPER INT NOT NULL,
    CONSTRAINT FK_USUARIO_PERSONA FOREIGN KEY (CODPER) REFERENCES PERSONAS(CODPER)
);

-- 4. ROLES
CREATE TABLE ROLES (
    CODR SERIAL PRIMARY KEY,
    NOMBRE VARCHAR(40) NOT NULL,
    ESTADO INT NOT NULL DEFAULT 1
);

-- 5. ROLUSU: relacion muchos a muchos entre ROLES y USUARIOS
CREATE TABLE ROLUSU (
    CODR INT NOT NULL,
    LOGIN VARCHAR(15) NOT NULL,
    PRIMARY KEY (CODR, LOGIN),
    CONSTRAINT FK_ROLUSU_ROL FOREIGN KEY (CODR) REFERENCES ROLES(CODR),
    CONSTRAINT FK_ROLUSU_USUARIO FOREIGN KEY (LOGIN) REFERENCES USUARIOS(LOGIN)
);

-- 6. MENUS: grupos de opciones (pantalla B-2)
CREATE TABLE MENUS (
    CODM SERIAL PRIMARY KEY,
    NOMBRE VARCHAR(40) NOT NULL,
    ESTADO INT NOT NULL DEFAULT 1
);

-- 7. ROLME: relacion muchos a muchos entre ROLES y MENUS (que menus ve cada rol)
CREATE TABLE ROLME (
    CODR INT NOT NULL,
    CODM INT NOT NULL,
    PRIMARY KEY (CODR, CODM),
    CONSTRAINT FK_ROLME_ROL FOREIGN KEY (CODR) REFERENCES ROLES(CODR),
    CONSTRAINT FK_ROLME_MENU FOREIGN KEY (CODM) REFERENCES MENUS(CODM)
);

-- 8. PROCESOS: tabla estatica de procesos/enlaces del sistema
CREATE TABLE PROCESOS (
    CODP SERIAL PRIMARY KEY,
    NOMBRE VARCHAR(40) NOT NULL,
    ENLACE VARCHAR(60) NOT NULL,
    ESTADO INT NOT NULL DEFAULT 1
);

-- 9. MEPRO: relacion muchos a muchos entre MENUS y PROCESOS (que opciones tiene cada menu)
CREATE TABLE MEPRO (
    CODM INT NOT NULL,
    CODP INT NOT NULL,
    PRIMARY KEY (CODM, CODP),
    CONSTRAINT FK_MEPRO_MENU FOREIGN KEY (CODM) REFERENCES MENUS(CODM),
    CONSTRAINT FK_MEPRO_PROCESO FOREIGN KEY (CODP) REFERENCES PROCESOS(CODP)
);

-- 10. AREAS: areas a las que pertenecen los textos (nuevo en Proyecto Final, pantalla B-6)
CREATE TABLE AREAS (
    CODA SERIAL PRIMARY KEY,
    NOMBRE VARCHAR(40) NOT NULL,
    ESTADO INT NOT NULL DEFAULT 1     -- 1 = Activo, 0 = Anulado
);

-- 11. EDITORIALES: editoriales de los textos (nuevo en Proyecto Final, pantalla B-7)
CREATE TABLE EDITORIALES (
    CODE SERIAL PRIMARY KEY,
    NOMBRE VARCHAR(40) NOT NULL,
    ESTADO INT NOT NULL DEFAULT 1     -- 1 = Activo, 0 = Anulado
);

-- 12. TIPOS: tipo del texto, digital o impreso (nuevo en Proyecto Final, pantalla B-8)
CREATE TABLE TIPOS (
    CODTIPO SERIAL PRIMARY KEY,
    NOMBRE VARCHAR(40) NOT NULL,
    ESTADO INT NOT NULL DEFAULT 1,    -- 1 = Activo, 0 = Anulado
    SW INT NOT NULL DEFAULT 0         -- 1 = el tipo requiere subir el libro digital ("Con Documento"), 0 = por defecto
);

-- 13. AUTORES: autores de los textos (nuevo en Proyecto Final, pantalla B-9)
CREATE TABLE AUTORES (
    CODA SERIAL PRIMARY KEY,
    NOMBRE VARCHAR(60) NOT NULL,
    AP VARCHAR(40),
    AM VARCHAR(40),
    GENERO CHAR(1),                   -- F = Femenino, M = Masculino (opcional)
    ESTADO INT NOT NULL DEFAULT 1     -- 1 = Activo, 0 = Anulado
);

-- ============================================================
-- DATOS DE PRUEBA
-- ============================================================

-- Persona administrativa (el usuario admin)
INSERT INTO PERSONAS (CODPER, NOMBRE, AP, AM, GENERO, ESTADO, TIPOPER, FOTO)
VALUES (1, 'Mateo Alejandro', 'Sanchez', 'Maraz', 'M', 1, 'A', '1.webp');

INSERT INTO DATOS (CI, CODPER) VALUES ('13627905', 1);

INSERT INTO TELEFONOS (CODPER, NUMERO) VALUES (1, '76543210');

-- Password: admin123 (se debe reemplazar por un hash BCrypt real, ver README del backend)
INSERT INTO USUARIOS (LOGIN, PASSWD, ESTADO, CODPER)
VALUES ('admin', '$2a$10$CHANGE_THIS_FOR_A_REAL_BCRYPT_HASH_OF_admin123xxxxxxxx', 1, 1);

-- Roles
INSERT INTO ROLES (CODR, NOMBRE) VALUES (1, 'ADMINISTRADOR'), (2, 'BIBLIOTECARIO');

-- El usuario admin tiene ambos roles (asi se puede probar el cambio de rol)
INSERT INTO ROLUSU (CODR, LOGIN) VALUES (1, 'admin'), (2, 'admin');

-- Menus (grupos del sidebar tipo acordeon, pantalla B-2)
INSERT INTO MENUS (CODM, NOMBRE) VALUES (1, 'Sistema'), (2, 'Biblioteca');

-- Procesos (tabla estatica): cada enlace es una ruta real del frontend Angular
INSERT INTO PROCESOS (CODP, NOMBRE, ENLACE) VALUES
    (1, 'Personal',  '/personal'),
    (2, 'Roles',     '/roles'),
    (3, 'Menus',     '/menus'),
    (4, 'Usuarios',  '/usuarios'),
    (5, 'Prestamos', '/prestamos');

-- Que roles ven que menus
INSERT INTO ROLME (CODR, CODM) VALUES
    (1, 1),  -- ADMINISTRADOR ve Sistema
    (1, 2),  -- ADMINISTRADOR ve Biblioteca
    (2, 2);  -- BIBLIOTECARIO ve solo Biblioteca

-- Que procesos tiene cada menu
INSERT INTO MEPRO (CODM, CODP) VALUES
    (1, 1), (1, 2), (1, 3), (1, 4),  -- Sistema -> Personal, Roles, Menus, Usuarios
    (2, 5);                          -- Biblioteca -> Prestamos

-- ------------------------------------------------------------
-- Proyecto Final: procesos nuevos (rutas reales del frontend) dentro del menu Biblioteca
-- ------------------------------------------------------------
INSERT INTO PROCESOS (CODP, NOMBRE, ENLACE) VALUES
    (6, 'Areas',        '/areas'),
    (7, 'Editoriales',  '/editoriales'),
    (8, 'Tipos',        '/tipos'),
    (9, 'Autores',      '/autores');

INSERT INTO MEPRO (CODM, CODP) VALUES
    (2, 6), (2, 7), (2, 8), (2, 9);   -- Biblioteca -> Areas, Editoriales, Tipos, Autores

-- Datos de prueba (hay mas de 10 areas/editoriales y mas de 15 autores para probar el paginador)
INSERT INTO AREAS (CODA, NOMBRE) VALUES
    (1, 'Informatica'),
    (2, 'Matematicas'),
    (3, 'Fisica'),
    (4, 'Quimica'),
    (5, 'Biologia'),
    (6, 'Medicina'),
    (7, 'Derecho'),
    (8, 'Literatura'),
    (9, 'Historia'),
    (10, 'Geografia'),
    (11, 'Economia'),
    (12, 'Arte');

INSERT INTO EDITORIALES (CODE, NOMBRE) VALUES
    (1, 'Alfaguara'),
    (2, 'Planeta'),
    (3, 'Anagrama'),
    (4, 'Pearson'),
    (5, 'McGraw-Hill'),
    (6, 'Santillana'),
    (7, 'Oxford University Press'),
    (8, 'Reverte'),
    (9, 'Paidos'),
    (10, 'Siglo XXI'),
    (11, 'Limusa');

INSERT INTO TIPOS (CODTIPO, NOMBRE, SW) VALUES
    (1, 'Libro impreso', 0),
    (2, 'Revista', 0),
    (3, 'Libro digital', 1),
    (4, 'Tesis digital', 1);

INSERT INTO AUTORES (CODA, NOMBRE, AP, AM, GENERO) VALUES
    (1, 'Gabriel', 'Garcia', 'Marquez', 'M'),
    (2, 'Isabel', 'Allende', 'Llona', 'F'),
    (3, 'Mario', 'Vargas', 'Llosa', 'M'),
    (4, 'Julio', 'Cortazar', NULL, 'M'),
    (5, 'Jorge Luis', 'Borges', NULL, 'M'),
    (6, 'Pablo', 'Neruda', NULL, 'M'),
    (7, 'Gabriela', 'Mistral', NULL, 'F'),
    (8, 'Octavio', 'Paz', NULL, 'M'),
    (9, 'Carlos', 'Fuentes', 'Macias', 'M'),
    (10, 'Laura', 'Esquivel', NULL, 'F'),
    (11, 'Ernesto', 'Sabato', NULL, 'M'),
    (12, 'Eduardo', 'Galeano', 'Hughes', 'M'),
    (13, 'Andrew', 'Tanenbaum', NULL, 'M'),
    (14, 'Abraham', 'Silberschatz', NULL, 'M'),
    (15, 'Ian', 'Sommerville', NULL, 'M'),
    (16, 'Cay', 'Horstmann', NULL, 'M');

-- IMPORTANTE: como se insertaron ids a mano, hay que avanzar las secuencias SERIAL;
-- si no, al crear registros nuevos desde el CRUD daria "llave duplicada".
SELECT setval(pg_get_serial_sequence('personas', 'codper'), (SELECT MAX(CODPER) FROM PERSONAS));
SELECT setval(pg_get_serial_sequence('roles', 'codr'),      (SELECT MAX(CODR)   FROM ROLES));
SELECT setval(pg_get_serial_sequence('menus', 'codm'),      (SELECT MAX(CODM)   FROM MENUS));
SELECT setval(pg_get_serial_sequence('procesos', 'codp'),   (SELECT MAX(CODP)   FROM PROCESOS));
SELECT setval(pg_get_serial_sequence('areas', 'coda'),         (SELECT MAX(CODA)    FROM AREAS));
SELECT setval(pg_get_serial_sequence('editoriales', 'code'),   (SELECT MAX(CODE)    FROM EDITORIALES));
SELECT setval(pg_get_serial_sequence('tipos', 'codtipo'),      (SELECT MAX(CODTIPO) FROM TIPOS));
SELECT setval(pg_get_serial_sequence('autores', 'coda'),       (SELECT MAX(CODA)    FROM AUTORES));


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


-- ============================================================
-- DATOS DE PRUEBA del proyecto final (solo para la base nueva)
-- Passwords de prueba: admin / admin123   y   alumno / alumno123
-- (el backend reemplaza los hashes de relleno por BCrypt reales al arrancar)
-- ============================================================

-- Rol de los estudiantes (usan la app movil)
INSERT INTO ROLES (CODR, NOMBRE) VALUES (3, 'ESTUDIANTE') ON CONFLICT DO NOTHING;

-- Estudiantes (publico): el 2 tiene usuario para probar la app movil
INSERT INTO PERSONAS (CODPER, NOMBRE, AP, AM, GENERO, ESTADO, TIPOPER) VALUES
    (2, 'Maria Fernanda', 'Rojas', 'Vaca', 'F', 1, 'P'),
    (3, 'Luis Alberto', 'Mamani', 'Choque', 'M', 1, 'P'),
    (4, 'Carla', 'Flores', 'Aguilar', 'F', 1, 'P')
ON CONFLICT DO NOTHING;

INSERT INTO DATOS (CI, CODPER) VALUES ('8123456', 2), ('9234567', 3), ('7345678', 4) ON CONFLICT DO NOTHING;
INSERT INTO TELEFONOS (CODPER, NUMERO) VALUES (2, '70011223'), (3, '71122334') ON CONFLICT DO NOTHING;

INSERT INTO USUARIOS (LOGIN, PASSWD, ESTADO, CODPER)
VALUES ('alumno', '$2a$10$CHANGE_THIS_FOR_A_REAL_BCRYPT_HASH_OF_alumno123xxxxxxx', 1, 2)
ON CONFLICT DO NOTHING;
INSERT INTO ROLUSU (CODR, LOGIN) VALUES (3, 'alumno') ON CONFLICT DO NOTHING;

-- Textos (1 a 4 impresos, 5 y 6 digitales con PDF en backend/documentos)
INSERT INTO TEXTOS (CODT, TITULO, RESUMEN, ISBN, EDICION, FECHAPUB, ESTADO, CODA, CODE) VALUES
    (1, 'Sistemas Operativos Modernos', 'Conceptos de procesos, memoria, archivos y seguridad.', '9786073205467', 4, '2015-03-10', 1, 1, 4),
    (2, 'Fundamentos de Bases de Datos', 'Modelo relacional, SQL y diseño de bases de datos.', '9788448190330', 6, '2014-06-01', 1, 1, 5),
    (3, 'Ingenieria de Software', 'Procesos de desarrollo, requisitos y pruebas.', '9786073221405', 9, '2011-05-20', 1, 1, 4),
    (4, 'Cien Años de Soledad', 'Historia de la familia Buendia en Macondo.', '9788420471839', 1, '1967-05-30', 1, 8, 1),
    (5, 'Introduccion a la Informatica (digital)', 'Texto digital de introduccion a la informatica.', NULL, 1, '2020-02-15', 1, 1, 4),
    (6, 'Guia de Programacion Java (digital)', 'Guia digital de programacion orientada a objetos con Java.', NULL, 2, '2022-08-01', 1, 1, 7)
ON CONFLICT DO NOTHING;

INSERT INTO TIPOTEX (CODT, CODTIPO, DOCUM) VALUES
    (1, 1, NULL), (2, 1, NULL), (3, 1, NULL), (4, 1, NULL),
    (5, 3, '5_introduccion-informatica.pdf'),
    (6, 3, '6_guia-java.pdf')
ON CONFLICT DO NOTHING;

INSERT INTO ESCRIBEN (CODA, CODT) VALUES
    (13, 1), (14, 2), (15, 3), (1, 4), (16, 6), (15, 5)
ON CONFLICT DO NOTHING;

-- Ejemplares fisicos (CODINV = numero de inventario)
INSERT INTO EJEMPLARES (CODINV, DISPONIBLE, ESTADO, CODT, PER_RESP) VALUES
    (1001, 1, 1, 1, 'admin'), (1002, 1, 1, 1, 'admin'),
    (1003, 1, 1, 2, 'admin'), (1004, 1, 1, 2, 'admin'),
    (1005, 1, 1, 3, 'admin'), (1006, 1, 1, 4, 'admin'),
    (1007, 1, 1, 4, 'admin'), (1008, 1, 1, 4, 'admin')
ON CONFLICT DO NOTHING;

-- Un prestamo de ejemplo (para la app movil: usuario "alumno")
INSERT INTO MPRESTAMO (CODP, FECHA, FINI, FFIN, TIPOPRES, ESTADO, CI, LOGIN)
VALUES (1, CURRENT_DATE, CURRENT_DATE, CURRENT_DATE + 7, 1, 1, '8123456', 'admin')
ON CONFLICT DO NOTHING;
INSERT INTO DPRESTAMO (CODP, CODINV, ESTADO) VALUES (1, 1001, 1), (1, 1003, 1) ON CONFLICT DO NOTHING;
UPDATE EJEMPLARES SET DISPONIBLE = 0 WHERE CODINV IN (1001, 1003);

-- Mas textos para probar los paginadores (paginas de 15)
SELECT setval(pg_get_serial_sequence('textos', 'codt'), 6);
INSERT INTO TEXTOS (TITULO, RESUMEN, CODA, CODE)
SELECT 'Texto de prueba ' || g, 'Texto generado para probar el paginador.', 2, 2
FROM generate_series(1, 14) AS g
WHERE NOT EXISTS (SELECT 1 FROM TEXTOS WHERE TITULO = 'Texto de prueba 1');
INSERT INTO TIPOTEX (CODT, CODTIPO, DOCUM)
SELECT t.CODT, 1, NULL FROM TEXTOS t
WHERE t.TITULO LIKE 'Texto de prueba %' AND NOT EXISTS (SELECT 1 FROM TIPOTEX x WHERE x.CODT = t.CODT);

-- Avanzar las secuencias (se insertaron ids a mano)
SELECT setval(pg_get_serial_sequence('personas', 'codper'), (SELECT MAX(CODPER) FROM PERSONAS));
SELECT setval(pg_get_serial_sequence('roles', 'codr'),      (SELECT MAX(CODR)   FROM ROLES));
SELECT setval(pg_get_serial_sequence('textos', 'codt'),     (SELECT MAX(CODT)   FROM TEXTOS));
SELECT setval(pg_get_serial_sequence('mprestamo', 'codp'),  (SELECT MAX(CODP)   FROM MPRESTAMO));
