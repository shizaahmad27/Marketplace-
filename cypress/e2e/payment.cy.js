// cypress/e2e/buy-item.cy.js

describe('Buy Item Flow', () => {
  beforeEach(() => {
    // Login before each test
    cy.visit('http://localhost:5173/login');
    cy.get('#email-field').type('john.doe@example.com');
    cy.get('#password-field').type('password123');
    cy.get('button[type="submit"]').click();

  });
  it('should validate payment form fields', () => {
    // Go directly to payment page
    cy.visit('http://localhost:5173/payment/123');

    // Try to submit with empty form
    cy.get('[data-cy="pay-button"]').click();

    // Check for validation errors
    cy.get('.error-message').should('be.visible');

    // Test basic validation on important fields
    cy.get('#card-number').type('1234');
    cy.get('#card-name').click(); // click away to trigger validation
    cy.get('.error-message').should('contain', 'Card number must have 16 digits');

    // Fix the form and check submit button becomes enabled
    cy.get('#card-name').type('John Doe');
    cy.get('#card-number').clear().type('4111111111111111');
    cy.get('#expiry-date').type('1225');
    cy.get('#cvv').type('123');
    cy.get('#street-address').type('Storgata 1');
    cy.get('#city').type('Oslo');

    cy.get('.btn-submit').should('not.be.disabled');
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