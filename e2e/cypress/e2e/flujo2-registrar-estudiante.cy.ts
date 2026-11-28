// Flujo 2: registrar un estudiante (Pantalla 2 · /prestamos)
describe('Flujo 2 · Registrar un estudiante', () => {
  it('registra un estudiante nuevo y queda ACTIVO', () => {
    const dni = String(Date.now()).slice(-8);

    cy.visit('/prestamos');
    cy.get('[data-cy=nombre]').type('Estudiante Cypress');
    cy.get('[data-cy=dni]').type(dni);
    cy.get('[data-cy=registrar-estudiante]').click();

    cy.get('[data-cy=mensaje-estudiante]').should('contain', 'Estudiante registrado').and('contain', 'ACTIVO');
  });

  it('rechaza un DNI repetido con el mensaje del backend', () => {
    const dni = String(Date.now()).slice(-8);

    cy.request('POST', '/api/estudiantes', { nombre: 'Ya existe', dni });

    cy.visit('/prestamos');
    cy.get('[data-cy=nombre]').type('Otro nombre');
    cy.get('[data-cy=dni]').type(dni);
    cy.get('[data-cy=registrar-estudiante]').click();

    cy.get('[data-cy=mensaje-estudiante]').should('contain', 'Ya existe un estudiante con el DNI');
  });
});
