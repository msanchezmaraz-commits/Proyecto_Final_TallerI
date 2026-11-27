# Sistema de Control e Inventario Bibliotecario — Proyecto Final (Taller I, UAJMS 2026)

Spring Boot 4 (Java 25) + PostgreSQL · Angular 20 (web) · Ionic (app móvil).

```
Proyecto_Final_TallerI/
├── backend/        API REST (Spring Boot, JPA + JdbcTemplate, JWT)
│   ├── sql/        01_schema_completo_final.sql  (BD completa desde cero + datos de prueba)
│   │               02_actualizar_de_v4_a_final.sql (solo si ya tienes la BD de la Presentación #4)
│   ├── documentos/ libros digitales (PDF de ejemplo incluidos)
│   └── fotos/      fotos de personas
├── frontend/       Aplicación web Angular
├── ionic-app/      Código de la app móvil (carpeta src/)
└── BasedeDatos.txt copia del script completo
```

## 1. Base de datos (PostgreSQL)

**Opción A – base nueva (recomendada):**
1. En pgAdmin crea una base de datos llamada `bibliotecafinal`.
2. Abre *Query Tool* sobre esa base, pega **todo** el contenido de `backend/sql/01_schema_completo_final.sql` y ejecútalo (F5).

**Opción B – conservar tu base de la Presentación #4:** ejecuta `backend/sql/02_actualizar_de_v4_a_final.sql` sobre tu base actual
(y cambia el nombre de la base en el paso 2). No agrega datos de prueba.

## 2. Backend

1. Abre `backend/src/main/resources/application.properties` y revisa que coincidan tu **usuario y clave de PostgreSQL** y el nombre de la base (`bibliotecafinal`).
2. Eclipse: *File → Import → Existing Maven Projects* → carpeta `backend` → clic derecho en el proyecto → *Run As → Spring Boot App* (o ejecuta la clase `BibliotecaApplication`).
   Por consola: `cd backend` y `mvn spring-boot:run`.
3. Debe quedar escuchando en `http://localhost:8080`. Al arrancar prepara solo los passwords de prueba.

Usuarios de prueba:

| Usuario | Password | Para qué |
|---|---|---|
| `admin` | `admin123` | Administrador (toda la web) |
| `alumno` | `alumno123` | Estudiante: tiene un préstamo de ejemplo para la app móvil |

## 3. Frontend web

```
cd frontend
npm install
npm start          # abre http://localhost:4200
```

La URL del backend está en `frontend/src/environments/environment.ts`.

La pantalla por defecto (sin iniciar sesión) es **B-20 Búsqueda de ejemplares digitales**. Para administrar, clic en el ícono de usuario (arriba a la derecha) → *Conectarse*.

## 4. App móvil (Ionic)

La carpeta `ionic-app/src` trae el código de la app (login + lista de préstamos). Hay dos formas de usarla:

**Opción A – dentro de tu proyecto `proyBlank` (recomendada, así usa tus mismas versiones):**
1. Copia `ionic-app/src/app/` encima de `src/app/` de tu proyecto y `ionic-app/src/environments/` a `src/environments/`.
2. Revisa `src/main.ts` para que use `appConfig` y `AppComponent` (como en `app.config.ts` de esta carpeta). Si tu `app.config.ts` ya tiene otros providers (por ejemplo `provideZonelessChangeDetection`), solo agrega `provideHttpClient(withInterceptors([authInterceptor]))`.
3. Si tu proyecto importa los componentes de Ionic desde `'@ionic/angular'` (y no `'@ionic/angular/standalone'`), cambia **esa única línea** en `src/app/ionic-imports.ts`.

**Opción B – proyecto nuevo:**
```
npm install -g @ionic/cli
ionic start biblioteca-movil blank --type=angular
```
y luego copia `src/app` y `src/environments` como en la opción A.

Ejecutar: `ionic serve` (abre `http://localhost:8100`). Entra con `alumno` / `alumno123`: se listan sus préstamos y al tocar uno se despliegan sus libros.
En un celular o emulador cambia `apiUrl` en `src/environments/environment.ts` (ahí están los valores a usar).

## 5. Qué trae cada pantalla del PDF

| PDF | Pantalla | Ruta web |
|---|---|---|
| B-1, B-2, B-3 | Estructura, menús por rol, conectar / desconectar, foto | (layout) |
| B-4 | Gestión Usuarios (Personal) | `/personal` |
| B-5 | Diálogo de confirmación (se usa antes de guardar / modificar / eliminar) | — |
| B-6 a B-9 | Áreas, Editoriales, Tipos, Autores | `/areas` `/editoriales` `/tipos` `/autores` |
| **B-10** | **Gestión Textos** (autores, documento digital si el tipo tiene SW = 1, ver / imprimir) | `/textos` |
| **B-11** | **Gestión de Ejemplares** (nro. de inventario único) | `/ejemplares` |
| **B-12** | **Gestión Préstamos** (ejemplares libres, comprobante imprimible) | `/prestamos` |
| **B-13** | **Gestión Devoluciones** | `/devoluciones` |
| **B-14** | **Anulación de Devoluciones** | `/anular-devoluciones` |
| B-15, B-16 | Roles y Menús (filtro, Activos/Bajas/Todos, paginador, habilitar) | `/roles` `/menus` |
| **B-17** | **Asignar procesos a un menú** (tabla MEPRO) | `/asignar-procesos` |
| **B-18** | **Asignar menús a un rol** (tabla ROLME) | `/asignar-menus` |
| **B-19** | **Asignar roles a un usuario** (tabla ROLUSU) | `/asignar-roles` |
| **B-20 / B-20.1** | **Búsqueda pública de ejemplares digitales y visor** | `/` y `/ejemplar/:codt` |
| 8 | **App móvil Ionic** | `ionic-app` |

Paginadores: 15 elementos en personas, autores, textos, roles, préstamos, devoluciones; 10 en áreas, editoriales, tipos, menús, ejemplares y asignaciones.

## 6. Decisiones de diseño que conviene conocer (por si el inge pregunta)

- **Tablas nuevas** (8): TEXTOS, TIPOTEX, ESCRIBEN, EJEMPLARES, MPRESTAMO, DPRESTAMO, MDEVOL, DDEVOL → 22 tablas, como el PDF.
- A **TEXTOS** se le agregó la columna `ESTADO` (el PDF no la lista, pero B-10 necesita Activos / Bajas / Todos).
- **EJEMPLARES.DISPONIBLE**: `1 = Libre`, `0 = Ocupado`. **DPRESTAMO.ESTADO**: `1 = Prestado`, `0 = Devuelto`. **MPRESTAMO.TIPOPRES**: `1 = Domicilio`, `2 = En sala`.
- Los módulos nuevos usan **JdbcTemplate** (el PDF lo menciona en el marco teórico); los CRUD anteriores siguen con JPA.
- Prestar deja el ejemplar ocupado; devolver lo libera; anular una devolución lo vuelve a dejar prestado (y se rechaza si otro ya lo prestó). Un préstamo con devoluciones activas no se puede eliminar sin anular antes esas devoluciones.
- Cambiar el número de inventario de un ejemplar actualiza en cascada sus préstamos y devoluciones.
- El campo **[5] de B-13** admite número de préstamo o número de inventario (el PDF dice "inventario" pero la imagen dice "Nro. Préstamo").
- Los documentos digitales se guardan en `backend/documentos` y en TIPOTEX solo va el nombre del archivo.
- El saludo del login se quitó (el backend responde `""`).
- `/api/usuarios/**` quedó restringido al rol ADMINISTRADOR. Un administrador no puede quitarse a sí mismo el rol ADMINISTRADOR en B-19.
- El PDF menciona Servlets/Velocity/Tomcat; el proyecto usa Spring Boot (Tomcat embebido) + Angular, igual que en las presentaciones anteriores.

## 7. Problemas comunes

- *No conecta a la base:* revisa usuario / clave / nombre de base en `application.properties`.
- *El navegador dice "No se pudo conectar con el backend":* el backend no está corriendo en el puerto 8080.
- *Error de CORS desde Ionic en un celular:* agrega el origen que use tu app en `app.cors.allowed-origins`.
- *No veo las pantallas nuevas en el menú lateral:* cierra sesión y vuelve a entrar (el menú se carga al ingresar); si usas una base antigua ejecuta el script 02, o asigna los procesos a un menú desde `/asignar-procesos`.
