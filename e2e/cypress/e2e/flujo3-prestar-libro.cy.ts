// Flujo 3: prestar un libro y ver bajar sus ejemplares; luego devolverlo (Pantalla 2 · /prestamos)
describe('Flujo 3 · Prestar y devolver un libro', () => {
  it('el préstamo baja un ejemplar y la devolución lo restituye', () => {
    const isbn = `978-${Date.now()}`;
    const dni = String(Date.now()).slice(-8);

    // Datos de partida creados por la API para que la prueba no dependa de datos manuales
    cy.request('POST', '/api/libros', { isbn, titulo: 'Libro E2E', autor: 'Equipo QA', ejemplaresDisponibles: 3 })
      .its('body.id')
      .then((libroId) => {
        cy.request('POST', '/api/estudiantes', { nombre: 'Estudiante E2E', dni })
          .its('body.id')
          .then((estudianteId) => {
            cy.visit('/prestamos');

            cy.get('[data-cy=estudiante-id]').type(String(estudianteId));
            cy.get('[data-cy=libro-id]').type(String(libroId));
            cy.get('[data-cy=registrar-prestamo]').click();
            cy.get('[data-cy=mensaje-prestamo]')
              .should('contain', 'registrado')
              .and('contain', 'Ejemplares disponibles')
              .and('contain', ': 2');

            // Se recupera el ID del préstamo desde el mensaje ("Préstamo 15 registrado...")
            cy.get('[data-cy=mensaje-prestamo]')
              .invoke('text')
              .then((texto) => {
                const prestamoId = /Préstamo (\d+)/.exec(texto)?.[1] ?? '';
                cy.get('[data-cy=prestamo-id]').type(prestamoId);
                cy.get('[data-cy=devolver-libro]').click();
                cy.get('[data-cy=mensaje-devolucion]').should('contain', 'devuelto').and('contain', ': 3');
              });
          });
      });
  });

  it('un libro sin ejemplares no se puede prestar (regla RN-03)', () => {
    const isbn = `978-${Date.now()}`;
    const dni = String(Date.now()).slice(-8);

    cy.request('POST', '/api/libros', { isbn, titulo: 'Agotado', autor: 'Equipo QA', ejemplaresDisponibles: 0 })
      .its('body.id')
      .then((libroId) => {
        cy.request('POST', '/api/estudiantes', { nombre: 'Estudiante E2E', dni })
          .its('body.id')
          .then((estudianteId) => {
            cy.visit('/prestamos');
            cy.get('[data-cy=estudiante-id]').type(String(estudianteId));
            cy.get('[data-cy=libro-id]').type(String(libroId));
            cy.get('[data-cy=registrar-prestamo]').click();
            cy.get('[data-cy=mensaje-prestamo]').should('contain', 'No hay ejemplares disponibles');
          });
      });
  });
});
