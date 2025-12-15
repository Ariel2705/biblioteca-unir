# Resumen de pruebas generadas

Este documento lista las pruebas agregadas (unitarias, integración y E2E fixtures) y cómo ejecutarlas.

## Resumen rápido
- Pruebas unitarias (backend): `BookServiceTest`, `LoanServiceTest`.
- Pruebas de integración (controllers): `BookControllerIntegrationTest`, `LoanControllerIntegrationTest`.
- Pruebas E2E (frontend): `cypress/e2e/catalog.cy.ts`, `cypress/e2e/loan.cy.ts` (uso de fixtures `books.json`).

## Detalle de pruebas unitarias (backend)

- `backend/src/test/java/com/example/biblioteca/service/BookServiceTest.java`
  - `save_setsAvailableCopies_whenNull` — Verifica que `save` asigna `availableCopies` cuando es null.
  - `list_delegatesToRepository` — Verifica delegación a `BookRepository.findAll`.
  - `delete_callsRepositoryDeleteById` — Verifica eliminación por id.

- `backend/src/test/java/com/example/biblioteca/service/LoanServiceTest.java`
  - `createLoan_success_reducesAvailableCopies_andSavesLoan` — Flujo feliz de creación de préstamo; decrementa `availableCopies` y persiste `Loan`.
  - `createLoan_throwsWhenNoCopiesAvailable` — Caso negativo: lanza `IllegalStateException` cuando no hay copias.
  - `returnLoan_marksReturned_andIncrementsBookCopies` — Flujo de devolución: marca `RETURNED` y aumenta `availableCopies`.

## Detalle de pruebas de integración (controllers)

- `backend/src/test/java/com/example/biblioteca/controller/BookControllerIntegrationTest.java` (`@WebMvcTest`)
  - `getCatalog_returnsPageWithBooks` — Mock de `BookService.list`, verifica JSON paginado con `content[0].title`.
  - `getBook_byId_returnsBook` — Mock de `BookService.get`, verifica respuesta 200 y `title`.

- `backend/src/test/java/com/example/biblioteca/controller/LoanControllerIntegrationTest.java` (`@WebMvcTest`)
  - `createLoan_returns201_whenSuccessful` — Simula `UserRepository` y `BookRepository` y `LoanService.createLoan`, espera 201 y campo `id`.
  - `createLoan_returns409_whenNoCopies` — Simula `LoanService.createLoan` lanzando `IllegalStateException`, espera 409.

## Pruebas E2E (Cypress fixtures)

- `frontend/cypress/e2e/catalog.cy.ts`
  - Comprueba que la lista del catálogo renderiza libros del fixture y que la búsqueda y detalle muestran resultados esperados.

- `frontend/cypress/e2e/loan.cy.ts`
  - Verifica validación del formulario de préstamo, intercepta `POST /api/loans` y comprueba la actualización de disponibilidad en UI.

Fixtures:
- `frontend/cypress/fixtures/books.json` — Lista de ejemplo con dos libros (Clean Code, The Pragmatic Programmer).

## Cómo ejecutar las pruebas

- Backend (Maven):
```bash
cd backend
mvn -q test
```

- Generar reporte de cobertura JaCoCo:
```bash
cd backend
mvn test
# Reporte generado en target/site/jacoco/index.html
```

- Frontend (Cypress):
```bash
cd frontend
npm install
npm run cypress:open    # interfaz
# o
npm run cypress:run     # headless
```

## Ubicación de archivos de prueba añadidos

- `backend/src/test/java/com/example/biblioteca/service/BookServiceTest.java`
- `backend/src/test/java/com/example/biblioteca/service/LoanServiceTest.java`
- `backend/src/test/java/com/example/biblioteca/controller/BookControllerIntegrationTest.java`
- `backend/src/test/java/com/example/biblioteca/controller/LoanControllerIntegrationTest.java`
- `frontend/cypress/e2e/catalog.cy.ts`
- `frontend/cypress/e2e/loan.cy.ts`
- `frontend/cypress/fixtures/books.json`

## Notas y recomendaciones
- Las pruebas unitarias usan Mockito para aislar dependencias y no requieren base de datos.
- Las pruebas de integración usan `@WebMvcTest` con `@MockBean` para evitar acceso a la capa de persistencia.
- JaCoCo está configurado en `backend/pom.xml` para preparar el agente y generar el reporte en la fase `test`.
