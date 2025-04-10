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

    cy.get('.send-button').click();

    cy.get('.message-content').should('exist').and('not.be.empty');
  });
});