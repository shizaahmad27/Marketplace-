// cypress/e2e/contact-seller.cy.js

describe('Contact Seller Flow', () => {
  beforeEach(() => {
    cy.visit('http://localhost:5173/login');
    cy.get('#email-field').type('john.doe@example.com');
    cy.get('#password-field').type('password123');
    cy.get('button[type="submit"]').click();

    cy.url().should('include', '/home');

  });

  it('should navigate to an item and send a message to the seller', () => {

    cy.visit('http://localhost:5173/item/191')

    cy.contains('button', 'Contact Seller', { timeout: 10000 }).should('exist');

    cy.contains('button', 'Contact Seller').click({ force: true });

    cy.get('textarea').should('be.visible').clear().type('Hi, is this still available?');

    cy.get('.send-button').click();

    cy.contains('Hi, is this still available?').should('exist');
  });
});