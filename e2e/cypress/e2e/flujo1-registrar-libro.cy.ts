// Flujo 1: registrar un libro y verlo en la lista (Pantalla 1 · /libros)
describe('Flujo 1 · Registrar un libro', () => {
  it('registra un libro y aparece en el catálogo', () => {
    const isbn = `978-${Date.now()}`;

    cy.visit('/libros');
    cy.get('[data-cy=isbn]').type(isbn);
    cy.get('[data-cy=titulo]').type('Pruebas con Cypress');
    cy.get('[data-cy=autor]').type('Equipo QA');
    cy.get('[data-cy=ejemplares]').clear().type('4');
    cy.get('[data-cy=registrar-libro]').click();

    cy.get('[data-cy=mensaje]').should('contain', 'registrado correctamente');
    cy.get('[data-cy=tabla-libros]').should('contain', isbn).and('contain', 'DISPONIBLE');
  });

  it('muestra los errores de validación si falta el ISBN', () => {
    cy.visit('/libros');
    cy.get('[data-cy=registrar-libro]').click();

    cy.get('[data-cy=errores]').should('contain', 'El ISBN es obligatorio');
  });
});
