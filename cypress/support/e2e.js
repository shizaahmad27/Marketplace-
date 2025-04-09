// cypress/support/e2e.js
import './commands'
import 'cypress-file-upload';

// or things like:
Cypress.on('uncaught:exception', () => false)
