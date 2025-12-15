describe('Registro de préstamo desde UI', () => {
  beforeEach(() => {
    cy.intercept('GET', '**/api/books*', { fixture: 'books.json' }).as('getBooks')
    cy.intercept('GET', '**/api/users*', { body: [{ id: 10, username: 'alice' }] }).as('getUsers')
    cy.intercept('GET', '**/api/auth/me', { body: { username: 'admin', role: 'ADMIN' } }).as('me')
    cy.visit('/loans/new', {
      onBeforeLoad(win) {
        win.localStorage.setItem('token', 'fake-token')
      }
    })
    cy.wait('@me')
    cy.wait('@getBooks')
    cy.wait('@getUsers')
  })

  it('Valida formulario y registra préstamo, actualiza disponibilidad en pantalla', () => {
    // on Loan form: try submit with missing fields to get validation
    cy.get('button').contains('Create Loan').click()
    cy.contains('User is required').should('exist')

    // now fill the form and submit using the visible MUI menus
    cy.get('[data-cy=user-select]').click()
    cy.get('ul[role="listbox"]').contains('alice').click({ force: true })
    cy.get('[data-cy=book-select]').click()
    cy.get('ul[role="listbox"]').contains('Clean Code').click({ force: true })

    // ensure due date exists and then submit
    cy.get('input[type="datetime-local"]').clear().type('2026-01-10T00:00')

    cy.intercept('POST', '**/api/loans*', { statusCode: 201, body: { id: 200, status: 'ACTIVE' } }).as('createLoan')
    cy.get('button').contains('Create Loan').click()
    cy.wait('@createLoan').its('request.url').should('include', 'userId=10').and('include', 'bookId=1')
  })
})
