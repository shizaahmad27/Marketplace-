// cypress/e2e/registerTest.cy.ts

describe('Register View', () => {
  beforeEach(() => {
    // Visit the register page before each test
    cy.visit('http://localhost:5173/register');

    // Wait for elements to be available
    cy.get('#first-name-field').should('exist');
  });

  it('should display all form fields', () => {
    // Check if all form elements are visible
    cy.get('#first-name-field').should('exist');
    cy.get('#last-name-field').should('exist');
    cy.get('#username-field').should('exist');
    cy.get('#email-field').should('exist');
    cy.get('#password-field').should('exist');
    cy.get('#confirm-password-field').should('exist');
    cy.get('.registration-button').should('exist');
  });

  it('should validate form fields', () => {
    // Get the registration button and click it
    cy.get('.registration-button').click();

    // Try typing in invalid data and check validation
    cy.get('#first-name-field').type('Jo').blur();

    // Wait for validation to occur
    cy.wait(500);

    // Check if we can get the validation error
    // Note: The specific selectors will depend on how errors are shown in your app
    cy.get('#first-name-field').parent().find('.error-message').should('exist');

    // Test email field
    cy.get('#email-field').type('invalid-email').blur();
    cy.wait(500);
    cy.get('#email-field').parent().find('.error-message').should('exist');

    // Test password field - focus to show validation component
    cy.get('#password-field').type('short').focus();

    // Check if password validation component appears
    cy.get('.password-validation').should('exist');

    // Test password mismatch
    cy.get('#password-field').clear().type('Password123').blur();
    cy.get('#confirm-password-field').type('Password456').blur();
    cy.wait(500);
    cy.get('#confirm-password-field').parent().find('.error-message').should('exist');
  });

  it('should successfully register with valid information', () => {
    // Intercept the API call
    cy.intercept('POST', '**/auth/signIn', {
      statusCode: 200,
      body: { message: 'registration success' }
    }).as('registerRequest');

    // Fill in the form with valid information
    cy.get('#first-name-field').type('John');
    cy.get('#last-name-field').type('Doe');
    cy.get('#username-field').type('johndoe');
    cy.get('#email-field').type('john.doe@example.com');
    cy.get('#password-field').type('Password123');
    cy.get('#confirm-password-field').type('Password123');

    // Submit the form
    cy.get('.registration-button').click();

    // Wait for the API request to complete
    cy.wait('@registerRequest').then((interception) => {
      // Verify the request payload
      expect(interception.request.body).to.have.property('firstname', 'John');
      expect(interception.request.body).to.have.property('lastname', 'Doe');
      expect(interception.request.body).to.have.property('username', 'johndoe');
      expect(interception.request.body).to.have.property('email', 'john.doe@example.com');
      expect(interception.request.body).to.have.property('password', 'Password123');
    });

    // Check if we were redirected to the login page
    cy.url().should('include', '/login');
  });

  it('should show loading state during submission', () => {
    // Intercept the API call with delay
    cy.intercept('POST', '**/auth/signIn', {
      statusCode: 200,
      delayMs: 1000,
      body: { message: 'registration success' }
    }).as('delayedRegister');

    // Fill in the form with valid information
    cy.get('#first-name-field').type('John');
    cy.get('#last-name-field').type('Doe');
    cy.get('#username-field').type('johndoe');
    cy.get('#email-field').type('john.doe@example.com');
    cy.get('#password-field').type('Password123');
    cy.get('#confirm-password-field').type('Password123');

    // Submit the form
    cy.get('.registration-button').click();

    // Check if the spinner is visible during loading
    // This finds the button and then looks for the spinner inside
    cy.get('.registration-button span.spinner').should('exist');

    // Wait for the request to complete
    cy.wait('@delayedRegister');

    // Check if we were redirected to the login page
    cy.url().should('include', '/login');
  });

  it('should handle registration failure', () => {
    // Intercept the API call with an error
    cy.intercept('POST', '**/auth/signIn', {
      statusCode: 400,
      body: { message: 'Username already exists' }
    }).as('failedRegister');

    // Check if fields are enabled
    cy.get('#first-name-field').should('not.be.disabled');
    cy.get('#last-name-field').should('not.be.disabled');
    cy.get('#username-field').should('not.be.disabled');
    cy.get('#email-field').should('not.be.disabled');
    cy.get('#password-field').should('not.be.disabled');
    cy.get('#confirm-password-field').should('not.be.disabled');

    // Fill in the form with valid information
    cy.get('#first-name-field').type('John');
    cy.get('#last-name-field').type('Doe');
    cy.get('#username-field').type('johndoe');
    cy.get('#email-field').type('john.doe@example.com');
    cy.get('#password-field').type('Password123');
    cy.get('#confirm-password-field').type('Password123');

    // Submit the form
    cy.get('.registration-button').click();

    // Wait for the API request to complete
    cy.wait('@failedRegister');

    // Check if error message is displayed
    cy.get('.error-message').should('exist');

    // Verify we stay on the registration page
    cy.url().should('include', '/register');
  });

  it('should navigate to login page when clicking the login link', () => {
    // Find the link with the login text - more specific selector
    cy.get('.signup-link').click();

    // Check if we were redirected to the login page
    cy.url().should('include', '/login');
  });

  it('should show and hide password when toggling visibility', () => {
    // Check if password field is enabled
    cy.get('#password-field').should('not.be.disabled');

    // Type a password
    cy.get('#password-field').type('Password123');

    // Password should be hidden by default
    cy.get('#password-field').should('have.attr', 'type', 'password');

    // Click the toggle visibility button
    cy.get('.toggle-password').first().click();

    // Password should now be visible
    cy.get('#password-field').should('have.attr', 'type', 'text');

    // Click again to hide
    cy.get('.toggle-password').first().click();

    // Password should be hidden again
    cy.get('#password-field').should('have.attr', 'type', 'password');
  });
});