describe('Admin Panel Functionality', () => {
  beforeEach(() => {

    cy.visit('http://localhost:5173/login', { timeout: 30000 });

    cy.get('#email-field').type('john.doe@example.com');
    cy.get('#password-field').type('password123');

    // Click the login button
    cy.get('[data-cy="login"]').click();

    // Wait for login to complete and redirect (adjust timeout as needed)
    cy.url().should('include', '/home', { timeout: 10000 });
    // Mock the user profile endpoint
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

    // Visit the new item form page
    cy.visit('http://localhost:5173/admin', { timeout: 30000 });
  });
  it('deletes an existing category', () => {
    cy.intercept('DELETE', '**/api/categories/delete/*', {
      statusCode: 200,
      body: { message: 'Category deleted successfully' }
    }).as('deleteCategory');

    cy.visit('http://localhost:5173/admin', { timeout: 30000 });

    // Select the category to delete
    cy.get('[data-cy="category-select"]').select('Test Category');

    // Trigger deletion
    cy.window().then(win => cy.stub(win, 'confirm').returns(true)); // Confirm dialog
    cy.get('[data-cy="category-delete"]').click();

    // Wait for the DELETE request
    cy.wait('@deleteCategory').then(interception => {
      expect(interception.response.statusCode).to.eq(200);
    });

    cy.get('[data-cy="category-select"]').should('not.contain', 'Test Category');

    cy.on('window:alert', (str) => {
      expect(str).to.equal('Category deleted successfully!');
    });
  });

  it('adds a new category', () => {
    cy.reload();

    cy.intercept('POST', '**/api/categories/add', {
      statusCode: 200,
      body: { id: 1 }
    }).as('addCategory');

    cy.get('#category-name').type('Test Category');
    cy.get('#category-description').type('This is a test category description');

    cy.get('.post-button').click();

    cy.on('window:alert', (str) => {
      expect(str).to.equal('Category posted successfully!');
    });

  });
  it('Delete item', () => {
    cy.intercept('POST', '**/api/items/delete/*', {
      statusCode: 200,
      body: { message: 'Item deleted successfully' }
    }).as('banUser');

    cy.get('[data-cy="item-select"]').select('Test Item');

    cy.window().then((win) => {
      cy.stub(win, 'confirm').returns(true);
    });

    cy.get('[data-cy="user-delete"]').click();
    cy.on('window:alert', (str) => {
      expect(str).to.equal('User deleted successfully!');
    });
  });

  it('Create user to delete', () => {
    cy.visit('http://localhost:5173/register');

    cy.get('#first-name-field').should('be.visible').type('User');
    cy.get('#last-name-field').should('be.visible').type('Delete');
    cy.get('#username-field').should('be.visible').type('user.delete');
    cy.get('#email-field').should('be.visible').type('userdelete@example.com');
    cy.get('#password-field').should('be.visible').type(12345678);
    cy.get('#confirm-password-field').should('be.visible').type(12345678);

    cy.get('[data-cy="submit"]').click();
  });

  it('Makes a user admin', () => {
    cy.get('[data-cy="user-select"]').select('userdelete@example.com');

    cy.window().then((win) => {
      cy.stub(win, 'confirm').returns(true);
    });

    cy.get('.make-admin-button').click();
    cy.on('window:alert', (str) => {
      expect(str).to.equal('User promoted to admin successfully!');
    });
  });


  it('bans a user', () => {
    cy.intercept('POST', '**/api/auth/*', {
      statusCode: 200,
      body: { message: 'User banned successfully' }
    }).as('banUser');

    cy.get('[data-cy="user-select"]').select('userdelete@example.com');

    cy.window().then((win) => {
      cy.stub(win, 'confirm').returns(true);
    });

    cy.get('[data-cy="user-delete"]').click();
    cy.on('window:alert', (str) => {
      expect(str).to.equal('User deleted successfully!');
    });
  });
});
