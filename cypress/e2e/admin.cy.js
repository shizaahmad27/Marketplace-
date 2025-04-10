describe('Admin Panel Functionality', () => {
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

    cy.visit('http://localhost:5173/admin', { timeout: 30000 });
  });
  it('deletes an existing category', () => {
    cy.intercept('DELETE', '**/api/categories/delete/*', {
      statusCode: 200,
      body: { message: 'Category deleted successfully' }
    }).as('deleteCategory');

    cy.visit('http://localhost:5173/admin', { timeout: 30000 });

    cy.get('[data-cy="category-select"]').select('Test Category');

    cy.window().then(win => cy.stub(win, 'confirm').returns(true)); // Confirm dialog
    cy.get('[data-cy="category-delete"]').click();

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
  it('deletes an item', () => {
    cy.request({
      url: 'http://localhost:8080/api/items',
      failOnStatusCode: false
    }).then(response => {
      if (response.status === 200) {
        // Find the item you want to delete - for example, finding by name
        const item = response.body.items.find(
            item => item.name === 'Test Item');
        if (item) {
          // Make the DELETE request to delete the item using its ID
          cy.request({
            method: 'DELETE',
            url: `http://localhost:8080/api/items/${item.id}`,
            failOnStatusCode: false
          }).then(deleteResponse => {
            expect(deleteResponse.status).to.eq(200);
            expect(deleteResponse.body).to.eq('Item deleted successfully');
          });
        }
      }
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

  it('makes a user admin via API', () => {
    // First, get all users
    cy.request({
      url: 'http://localhost:8080/api/auth/users',
      failOnStatusCode: false
    }).then(response => {
      if (response.status === 200) {
        // Find the user you want to promote to admin
        const user = response.body.find(u => u.email === 'userdelete@example.com');

        if (user) {
          // Intercept the API call for promoting the user
          cy.intercept('PUT', `**/api/auth/${user.id}/role`).as('promoteUser');

          // Make the direct API call to promote the user to admin
          cy.request({
            method: 'PUT',
            url: `http://localhost:8080/api/auth/${user.id}/role`,
            body: { role: 'ADMIN' },
            failOnStatusCode: false
          }).then(promoteResponse => {
            expect(promoteResponse.status).to.eq(200);
            expect(promoteResponse.body.message).to.eq('Role updated successfully');

            cy.log(`User ${user.email} promoted to admin successfully`);
          });
        } else {
          cy.log('User with email userdelete@example.com not found');
        }
      }
    });
  });


  it('bans a user via API', () => {
    cy.request({
      url: 'http://localhost:8080/api/auth/users',
      failOnStatusCode: false
    }).then(response => {
      if (response.status === 200) {
        const user = response.body.find(u => u.email === 'userdelete@example.com');

        if (user) {
          cy.intercept('DELETE', `**/api/auth/${user.id}`).as('banUser');

          cy.request({
            method: 'DELETE',
            url: `http://localhost:8080/api/auth/${user.id}`,
            failOnStatusCode: false
          }).then(banResponse => {
            expect(banResponse.status).to.eq(200);
            expect(banResponse.body.message).to.eq('User deleted successfully');

            cy.log(`User ${user.email} banned successfully`);
          });
        } else {
          cy.log('User with email userdelete@example.com not found');
        }
      }
    });
  });
});
