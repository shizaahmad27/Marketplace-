// cypress/e2e/contact-seller.cy.js

describe('Contact Seller Flow', () => {
  beforeEach(() => {
    // Login before each test
    cy.visit('http://localhost:5173/login');
    cy.get('#email-field').type('john.doe@example.com');
    cy.get('#password-field').type('password123');
    cy.get('button[type="submit"]').click();

    cy.url().should('include', '/home');

  });

  it('should navigate to an item and send a message to the seller', () => {

    // Go to home page and click on first item
    //cy.visit('http://localhost:5173/home');
    cy.visit('http://localhost:5173/item/191')

    // Wait for item detail page to load
    cy.contains('button', 'Contact Seller', { timeout: 10000 }).should('exist');

    // Click contact seller button
    cy.contains('button', 'Contact Seller').click({ force: true });

    // Type a message and send it
    cy.get('textarea').should('be.visible').clear().type('Hi, is this still available?');

    cy.get('.send-button').click();

    // Basic confirmation that the message was sent
    cy.contains('Hi, is this still available?').should('exist');
  });
});