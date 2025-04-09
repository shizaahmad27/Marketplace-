describe('Login Form - Input Validation', () => {
  beforeEach(() => {
    cy.visit('http://localhost:5173/login', { timeout: 30000 });
  })

  it('shows validation errors for empty fields on submit', () => {
    cy.get('[data-cy="login"]').click();
    cy.contains('All fields are required').should('exist');
  });

  it('should display error messages for invalid input fields', () => {
    cy.get('#email-field')
    .type('invalidemail')
    .blur();
    cy.contains('Email must be in a valid format');

    // Check password
    cy.get('#password-field')
    .type('12345')
    .blur();
    cy.contains('Password is required');
  });

  it('should display error message for login with non-existent account', () => {
    cy.get('#email-field')
    .type('non.existent@user.com')
    .blur();

    cy.get('#password-field')
    .type('12345678')
    .blur();

    cy.get('[data-cy="login"]').click();
    cy.contains('Innlogging feilet');
  });

  it('should send correct data to API when login button is clicked', () => {
    // Visit the login page
    cy.visit('http://localhost:5173/login');

    // Fill in the email field
    cy.get('#email-field').type('test@example.com');

    // Fill in the password field
    cy.get('#password-field').type('Password123!');

    // Intercept the login API request to verify its payload
    cy.intercept('POST', '/api/auth/login', (req) => {
      // Verify request payload contains correct email and password
      expect(req.body).to.include({
        email: 'john.doe@example.com',
        password: 'Password123'
      });

      // Let the request continue (don't mock the response)
      req.continue();
    }).as('loginRequest');

    // Click the login button
    cy.get('[data-cy="login"]').click();

    // Wait for the login API request to complete
    cy.wait('@loginRequest');
  });
})