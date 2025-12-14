# Biblioteca Digital — Guía Técnica

Pequeña guía para desarrolladores sobre cómo ejecutar, configurar y entender la arquitectura.

## Stack
- Backend: Spring Boot 3.1.x, Java 17, Maven, Spring Data JPA, Spring Security (JWT), H2 (dev)
- Frontend: React 18 + TypeScript, Vite, Axios, React Router v6, Material UI v5

## Ejecutar localmente
### Backend
1. Ir al directorio `backend` (raíz del proyecto si aplica).
2. Ejecutar: `mvn -DskipTests spring-boot:run` (levanta en `http://localhost:8080`).
3. Credenciales admin: `admin` / `admin123` (creado por `DataInitializer`).

### Frontend
1. Ir a `frontend`.
2. Instalar dependencias: `npm install`.
3. Ejecutar dev server: `npm run dev` (Vite) — `http://localhost:5173`.

## Endpoints principales (resumen)
- `POST /api/auth/login` — login, devuelve JWT
- `POST /api/auth/register` — registrar usuario
- `GET /api/books` — listar libros
- `POST /api/books` — crear libro (admin)
- `GET /api/loans` — listar préstamos
- `POST /api/loans` — crear préstamo (parámetros: `userId`, `bookId`, `dueDateIso` en formato `yyyy-MM-ddTHH:mm:ss` o `yyyy-MM-ddTHH:mm`)
- `POST /api/loans/{id}/return` — devolver préstamo
- `GET /api/users` — listar usuarios (admin)

## Base de datos
- Actualmente la app usa H2 para desarrollo (configuración en `application.properties`).
- Si quieres usar SQLite en producción:
  1. Reemplaza el `spring.datasource.url` por `jdbc:sqlite:./data/biblioteca.db`.
  2. Añade la dependencia `org.xerial:sqlite-jdbc` en `pom.xml`.
  3. Ten en cuenta que Hibernate puede necesitar un `Dialect` compatible con tu versión; prueba con una implementación de `SQLiteDialect` que sea compatible con Hibernate 6.x.
  4. Alternativamente, usa PostgreSQL para producción por compatibilidad y estabilidad.

## Notas de seguridad
- JWT firmado con clave en `JwtUtil`. Para producción, guarda `jwt.secret` en variable de entorno o `secrets` y cambia `jwt.expirationSeconds` según política.
- Asegura HTTPS en producción para proteger tokens en tránsito.

## Cambios recientes en autenticación
- Implementado `AuthProvider` (contexto React) y actualizado `useAuth` para compartir estado de autenticación en toda la app (archivo: `frontend/src/hooks/useAuth.tsx`).
- `ProtectedRoute` ahora usa `useAuth()` en lugar de leer directamente `localStorage`, evitando redirecciones inesperadas cuando el token se actualiza.

Prueba rápida (manual):
1. Levanta backend (`mvn -DskipTests spring-boot:run`) y frontend (`npm run dev`).
2. Inicia sesión en la UI con `admin` / `admin123`.
3. Verifica en la barra de navegación que aparece `Logout (admin)`.
4. Haz clic en `New Book` y `New Loan` — las pantallas deberían abrir sin redirigir a login.

Si sigues experimentando redirecciones, abre la consola del navegador y revisa:
- `localStorage.getItem('token')` (debe existir después del login)
- Requests fallidas en Network (401) — la app redirige al login en caso de 401.

## Estructura del proyecto (alto nivel)
- Backend: `controller` → `service` → `repository` (entidades: `User`, `Book`, `Loan`, `Author`, `Category`)
- Seguridad: `JwtFilter`, `SecurityConfig`, `JwtUtil`.
- Frontend: `src/pages` (vistas), `src/services` (llamadas a API), `src/hooks` (autenticación), `App.tsx` (rutas)

## Desarrollo y pruebas
- Ejecuta pruebas unitarias/back-end (`mvn test`) según estén disponibles.
- Usa Hot Reload de Vite para frontend.

## Problemas conocidos y decisiones
- Se usó H2 temporalmente para evitar incompatibilidades con dialectos SQLite/Hibernate.
- Si necesitas migraciones, integrar Flyway o Liquibase.

Si quieres, puedo añadir scripts de Docker Compose para levantar frontend + backend + DB (Postgres) y cubrir despliegue local reproducible.
