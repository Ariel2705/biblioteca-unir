# Instrucciones para ejecutar pruebas automatizadas

Backend (JUnit 5 + Mockito, integración Spring Boot)
- Ejecutar pruebas unitarias e integración desde la raíz del módulo `backend` usando Maven:

```bash
cd backend
mvn -q test
```

Notas:
- Las pruebas unitarias usan Mockito y no dependen de la base de datos.
- Las pruebas de integración usan `@WebMvcTest` / `@SpringBootTest` y `@MockBean` para evitar acceso a SQL real.

Frontend (Cypress E2E)
- Instalar dependencias en la carpeta `frontend` y abrir Cypress:

```bash
cd frontend
npm install
npm run cypress:open    # interfaz interactiva
# o para ejecutar headless:
npm run cypress:run
```

Notas:
- Los tests E2E usan `cy.intercept` y fixtures para simular las respuestas de la API, por lo que no requieren una API en ejecución para pruebas básicas. Para pruebas end-to-end reales, inicie el backend (`mvn spring-boot:run`) y el frontend (`npm run dev`) y luego ejecute Cypress.
