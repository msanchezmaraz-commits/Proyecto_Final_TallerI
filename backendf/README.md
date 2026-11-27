# Backend — Sistema de Control e Inventario Bibliotecario

Los pasos para ejecutar todo el proyecto están en el `README.md` de la carpeta principal.

Resumen: crear la base `bibliotecafinal`, ejecutar `sql/01_schema_completo_final.sql`, revisar
`src/main/resources/application.properties` (usuario y clave de PostgreSQL) y arrancar la clase `BibliotecaApplication`.
API en `http://localhost:8080/api` (Swagger no incluido). Usuarios de prueba: `admin / admin123` y `alumno / alumno123`.

Endpoints principales:

| Grupo | Ruta base | Acceso |
|---|---|---|
| Login | `POST /api/auth/login` | público |
| B-20 búsqueda y visor | `/api/publico/**` | público |
| Textos, ejemplares, préstamos, devoluciones | `/api/biblioteca/**` | ADMINISTRADOR y BIBLIOTECARIO |
| Roles, menús, asignaciones B-17/18/19 | `/api/admin/**` | ADMINISTRADOR |
| App móvil: préstamos del usuario | `GET /api/movil/prestamos` | cualquier usuario con sesión |
