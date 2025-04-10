describe('Registration Form - Input Validation', () => {
  beforeEach(() => {
    cy.request({
      url: 'http://localhost:8080/api/auth/users',
      failOnStatusCode: false
    }).then(response => {
      if (response.status === 200) {
        const user = response.body.find(u => u.email === 'john.doe@example.com');
        if (user) {
          cy.request({
            method: 'DELETE',
            url: `http://localhost:8080/api/auth/${user.id}`,
            failOnStatusCode: false
          });
        }
      }
    });

    cy.visit('http://localhost:5173/register', { timeout: 30000 });
  });

  it('shows validation errors for empty fields on submit', () => {
    //cy.get('[data-cy="submit"]').click();

    //cy.contains('Please fill out all fields correctly!').should('exist');
  });

  it('displays error messages for invalid input fields', () => {
    cy.get('#first-name-field').should('be.visible')
    .type('Jo')
    .blur();
    cy.contains('Name must be at least 3 characters long');

    cy.get('#last-name-field').should('be.visible')
    .type('Lo')
    .blur();
    cy.contains('Name must be at least 3 characters long');

    cy.get('#username-field').should('be.visible')
    .type('Us')
    .blur();
    cy.contains('Name must be at least 3 characters long');

    cy.get('#email-field')
    .type('invalidemail')
    .blur();
    cy.contains('Email must be in a valid format');

    cy.get('#password-field')
    .type('12345')
    .blur();
    cy.contains('Password must be at least 8 characters long');

    cy.get('#confirm-password-field')
    .type('123456')
    .blur();
    cy.contains('Passwords do not match');
  });

  it('should successfully register a user, make the correct API call, and redirect to the login page', () => {
    const userData = {
      firstname: 'John',
      lastname: 'Doe',
      username: 'john.doe',
      email: 'john.doe@example.com',
      password: 'password123'
    };

    cy.intercept('POST', 'http://localhost:8080/api/auth/signIn').as('registerAPI');
    cy.intercept('GET', 'http://localhost:8080/api/auth/users').as('getUsers');
    cy.intercept('POST', 'http://localhost:8080/api/auth/register').as('registerAlternative');

    cy.get('#first-name-field').should('be.visible').type(userData.firstname);
    cy.get('#last-name-field').should('be.visible').type(userData.lastname);
    cy.get('#username-field').should('be.visible').type(userData.username);
    cy.get('#email-field').should('be.visible').type(userData.email);
    cy.get('#password-field').should('be.visible').type(userData.password);
    cy.get('#confirm-password-field').should('be.visible').type(userData.password);

    cy.get('[data-cy="submit"]').click();

    cy.wait('@registerAPI', { timeout: 10000 }).then(interception => {
      expect(interception.request.method).to.equal('POST');

      expect(interception.request.body).to.include({
        firstname: userData.firstname,
        lastname: userData.lastname,
        username: userData.username,
        email: userData.email
      });

      expect(interception.request.body).to.have.property('password');

      expect(interception.response.statusCode).to.be.oneOf([200, 201]);

      expect(interception.response.body).to.exist;
    });

    cy.url().should('include', 'http://localhost:5173/login');

  });
});