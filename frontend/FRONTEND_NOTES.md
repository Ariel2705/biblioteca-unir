# Manual rápido — Biblioteca Digital (frontend)

- Levantar la app (desde la raíz del proyecto):
  - Backend (ya debe estar corriendo):

```bash
cd backend
mvn -DskipTests spring-boot:run
```

  - Frontend:

```bash
cd frontend
npm install
npm run dev
```

- Abrir en el navegador: http://localhost:5173/

- Usuarios disponibles (creados por defecto al arrancar el backend):
  - Admin: **usuario** `admin`, **contraseña** `admin123` (rol `ADMIN`)
  - Puedes registrarte con cualquier email/usuario desde la pantalla `Register`.

- Flujos y funcionalidades a probar:
  - Registrar un usuario y hacer login (Register -> Login).
  - Crear un libro (debe estar autenticado). Ir a `New Book`.
  - Listar libros en la página principal (`Books`). Buscar por título o ISBN.
  - Crear un préstamo (`New Loan`) — el formulario está protegido: inicia sesión.
  - Devolver un préstamo y ver historial (`History`).
  - Gestión de usuarios (lista `Users`) y operaciones administrativas para el rol `ADMIN`.

- Notas:
  - El backend expone la API en `http://localhost:8080/api/*` y usa JWT para autenticación.
  - El frontend guarda el `token` en `localStorage` tras el login/registro.
  - Interfaz actualizada usando Material UI; aún quedan componentes por estilizar.
