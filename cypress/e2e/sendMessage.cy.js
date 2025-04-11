// cypress/e2e/contact-seller.cy.js

describe('Contact Seller Flow', () => {
  beforeEach(() => {
    cy.visit('http://localhost:5173/login');
    cy.get('#email-field').type('john.doe@example.com');
    cy.get('#password-field').type('password123');

    // Intercept login request
    cy.intercept('POST', '**/api/auth/login').as('loginRequest');

    // Click login button
    cy.get('[data-cy="login"]').click();

    // Wait for login request to complete
    cy.wait('@loginRequest');


    cy.intercept('GET', '**/api/users/profile', {
      statusCode: 200,
      body: {
        id: 123,
        username: 'john.doe',
        email: 'john.doe@example.com',
        role: 'USER',
        firstname: 'John',
        lastname: 'Doe'
      }
    }).as('getUserProfile');

  });

  it('should navigate to an item and send a message to the seller', () => {

    cy.visit('http://localhost:5173/item/210')

    cy.contains('button', 'Contact Seller', { timeout: 10000 }).should('exist');

    cy.contains('button', 'Contact Seller').click({ force: true });

    cy.get('.send-button').click();

    cy.get('.message-content').should('exist').and('not.be.empty');
  });
});