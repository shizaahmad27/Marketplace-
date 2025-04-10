describe('New Item Form - Functionality & Validation', () => {
  beforeEach(() => {
    cy.visit('http://localhost:5173/login');
    cy.get('#email-field').type('john.doe@example.com');
    cy.get('#password-field').type('password123');
    cy.get('[data-cy="login"]').click();

    cy.url().should('include', '/home', { timeout: 10000 });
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

    cy.visit('http://localhost:5173/new-item', { timeout: 30000 });

  });

  it('displays all form elements correctly', () => {
    cy.get('.image-upload').should('be.visible');
    cy.get('#title-input').should('be.visible');
    cy.get('#brief-description').should('be.visible');
    cy.get('#full-description').should('be.visible');
    cy.get('#category').should('be.visible');
    cy.get('#price').should('be.visible');
    cy.get('#street-address').should('be.visible');
    cy.get('#postal-code').should('be.visible');
    cy.get('#city').should('be.visible');
    cy.get('#country').should('be.visible');
    cy.get('.post-button').should('be.visible');
    cy.get('.test-button').should('be.visible');
  });

  it('validates required fields when submitting an empty form', () => {
    cy.get('.post-button').click();

    cy.on('window:alert', (text) => {
      expect(text).to.equal('Please fill out all required fields!');
    });
  });

  it('handles image uploads correctly', () => {
    cy.fixture('testImage.png', 'base64').then(fileContent => {
      cy.get('#file-input').attachFile({
        fileContent,
        fileName: 'testImage.png',
        mimeType: 'image/png'
      });

      cy.get('.preview-image').should('be.visible');
      cy.get('.preview-item').should('have.length', 1);

      cy.get('.remove-button').click();
      cy.get('.preview-item').should('not.exist');
    });
  });

  it('tracks character count for brief description', () => {
    const testText = 'This is a test description';
    cy.get('#brief-description').type(testText);
    cy.get('.char-count').contains(`${testText.length}/150`);
  });

  it('formats price input correctly', () => {
    cy.get('#price').type('123abc456');
    cy.get('#price').should('have.value', '123456');
  });

  it('tests the geocoding functionality', () => {
    cy.intercept('GET', 'https://nominatim.openstreetmap.org/search*', {
      statusCode: 200,
      body: [
        {
          lat: '63.4173119',
          lon: '10.4043984',
          address: 'Høgskoleringen 5',
          city: 'Trondheim',
          area_code: '7034',
          country: 'Norway'

        }
      ]
    }).as('geocodeAddress');

    cy.get('.test-button').click();

    cy.wait('@geocodeAddress');

    cy.get('.coordinates-display').should('contain', '63.4173119, 10.4043984');

    cy.get('#street-address').should('have.value', 'Høgskoleringen 5');
    cy.get('#postal-code').should('have.value', '7034');
    cy.get('#city').should('have.value', 'Trondheim');
    cy.get('#country').should('have.value', 'Norway');
  });


  it('successfully posts a new item with all fields filled correctly', () => {
    cy.intercept('GET', 'https://nominatim.openstreetmap.org/search*', {
      statusCode: 200,
      body: [
        {
          lat: '59.9138688',
          lon: '10.7522454',
          display_name: 'Storgata 1, 0157 Oslo, Norway'
        }
      ]
    }).as('geocodeAddress');

    cy.intercept('POST', '**/api/items/add', {
      statusCode: 201,
      body: { id: 456 }
    }).as('addItem');

    cy.intercept('POST', '**/api/images/add', {
      statusCode: 201,
      body: { message: 'Image uploaded successfully' }
    }).as('uploadImage');

    cy.get('#title-input').type('Test Item');
    cy.get('#brief-description').type('Test');
    cy.get('#full-description').type('Test');

    cy.get('#category').should('be.visible');

    cy.get('[data-cy="category-select"]').select('General Listings');

    cy.get('#price').type('2500');
    cy.get('#street-address').type('Storgata 1');
    cy.get('#postal-code').type('0157');
    cy.get('#city').type('Oslo');
    cy.get('#country')

    cy.fixture('testImage.png', 'base64').then(fileContent => {
      cy.get('#file-input').attachFile({
        fileContent,
        fileName: 'testImage.png',
        mimeType: 'image/png'
      });
    });

    cy.get('.post-button').click();

    cy.wait('@geocodeAddress');
    cy.wait('@addItem').then(interception => {
      expect(interception.request.body).to.include({
        name: 'Test Item',
        briefDescription: 'Test',
        price: 2500
      });

      expect(interception.request.body.location).to.include({
        address: 'Storgata 1',
        city: 'Oslo',
        areaCode: '0157',
        country: 'Norway'
      });
    });

    cy.wait('@uploadImage');

    cy.on('window:alert', (text) => {
      expect(text).to.equal('Item posted successfully!');
    });

    cy.url().should('include', '/user-profile');
  });
});