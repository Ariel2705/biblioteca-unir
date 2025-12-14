# Biblioteca Digital — Guía de Usuario

Bienvenido a la Biblioteca Digital. Esta guía rápida explica cómo usar la aplicación localmente.

## Acceso
- URL frontend: http://localhost:5173
- URL backend: http://localhost:8080
- Usuario admin por defecto: **admin** / **admin123** (creado al iniciar la app)

## Flujo principal
- Iniciar sesión: ve a la página de Login e ingresa credenciales.
- Registrar usuario: usa la página de Registro para crear una cuenta nueva.
- Ver libros: en "Libros" puedes ver la lista, buscar y filtrar.
- Crear/editar/borrar libros: (requerido ser admin) usa "New Book" o editar desde la lista; el botón de borrar solo está disponible para administradores.
- Préstamo: en "Préstamos" puedes crear un nuevo préstamo seleccionando usuario, libro y fecha de vencimiento.
- Devolver libro: en la lista de préstamos, presiona "Return" para marcar como devuelto.
- Usuarios: (admin) gestiona usuarios desde la sección "Usuarios".

## Notas importantes
- El frontend almacena el JWT en `localStorage` para autenticación en las peticiones.
- Algunas funciones (crear libros, ver usuarios) requieren rol de admin.
- Fechas de vencimiento deben ingresarse en formato ISO (ej. `2025-12-20T12:00:00`).

Si algo falla, revisa la consola del navegador y el log del backend (puerto 8080) para más detalles.
