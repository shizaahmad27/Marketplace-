// cypress/e2e/buy-item.cy.js

describe('Buy Item Flow', () => {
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
  it('Should validate payment form fields', () => {
    cy.visit('http://localhost:5173/payment/123');

    cy.get('#card-name').click();
    cy.get('body').click();
    cy.contains('Name on card is required').should('exist');

    cy.get('#card-number').should('be.visible')
    .type('1234')
    .blur();
    cy.contains('Card number must have 16 digits').should('exist');

    cy.get('#expiry-date').should('be.visible')
    .type('1222')
    .blur();
    cy.contains('Expiration date cannot be in the past').should('exist');

    cy.get('#cvv').should('be.visible')
    .type('1')
    .blur();
    cy.contains('CVV must be 3 digits').should('exist');

    cy.get('#street-address').click();
    cy.get('body').click();
    cy.contains('Street address is required').should('exist');

    cy.get('#postal-code').should('be.visible')
    .type('1')
    .blur();
    cy.contains('Postal code must be 4 digits').should('exist');

  });

  it('Complete payment', () => {
    // Visit item details page
    cy.visit('http://localhost:5173/payment/193');

    // Fill out payment form
    cy.get('#card-name').type('John Doe');
    cy.get('#card-number').type('4111111111111111');
    cy.get('#expiry-date').type('1225');
    cy.get('#cvv').type('123');

    // Fill out address
    cy.get('#street-address').type('Storgata 1');
    cy.get('#postal-code').type('0157');
    cy.get('#city').type('Oslo');
    cy.get('#country');

    // Submit payment
    cy.intercept('POST', '**/item/buy/*', {
      statusCode: 200,
      body: { success: true }
    }).as('buyItem');

    cy.get('[data-cy="pay-button"]').click();
  });
});