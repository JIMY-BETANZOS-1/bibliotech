import { defineConfig } from 'cypress';

export default defineConfig({
  e2e: {
    // Frontend de BiblioTech: docker compose (4200) o ng serve (4200)
    baseUrl: process.env['BIBLIOTECH_URL'] ?? 'http://localhost:4200',
    specPattern: 'cypress/e2e/**/*.cy.ts',
    supportFile: false,
    video: false,
  },
});
