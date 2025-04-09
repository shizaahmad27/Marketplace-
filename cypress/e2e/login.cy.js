describe('Login Form - Functionality & Validation', () => {
  beforeEach(() => {
    cy.visit('http://localhost:5173/login', { timeout: 30000 });
  });

  it('displays the login form with all required elements', () => {
    cy.get('#email-field').should('be.visible');
    cy.get('#password-field').should('be.visible');
    cy.get('[data-cy="login"]').should('be.visible');
    cy.get('.forgot-password-link').should('be.visible');
    cy.get('.login-link').should('be.visible');
  });

  it('shows validation errors for empty fields on submit', () => {
    cy.get('[data-cy="login"]').click();
    cy.contains('All fields are required').should('exist');
  });

  it('displays error messages for invalid input fields', () => {
    cy.get('#email-field').should('be.visible')
    .type('invalidemail')
    .blur();
    cy.contains('Email must be in a valid format').should('exist');

    cy.get('#password-field').should('be.visible')
    .type('short')
    .blur();
    cy.contains('Password is required').should('exist');
  });

  it('should successfully log in a user and redirect to the home page', () => {

    const userData = {
      email: 'john.doe@example.com',
      password: 'password123'
    };

    cy.intercept('POST', '**/api/auth/login', {
      statusCode: 200,
      body: {
        user: {
          id: '12345',
          email: userData.email,
          firstname: 'John',
          lastname: 'Doe'
        },
        token: 'fake-jwt-token-for-testing'
      }
    }).as('loginAPI');

    cy.get('#email-field').should('be.visible').type(userData.email);
    cy.get('#password-field').should('be.visible').type(userData.password);

    cy.get('.spinner-image').should('exist');

    cy.get('[data-cy="login"]').click();

    cy.wait('@loginAPI').then(interception => {
      expect(interception.request.method).to.equal('POST');

      expect(interception.request.body).to.deep.include({
        email: userData.email,
        password: userData.password
      });

      expect(interception.response.statusCode).to.equal(200);

      expect(interception.response.body).to.have.property('user');
      expect(interception.response.body).to.have.property('token');
    });

    cy.url().should('include', '/home');
  });

  it('should navigate to forgot password page when clicking on forgot password link', () => {
    cy.get('.forgot-password-link').click();
    cy.url().should('include', '/forgot-password');
  });

  it('should navigate to register page when clicking on register link', () => {
    cy.get('.login-link').click();
    cy.url().should('include', '/register');
  });
});