// cypress/e2e/login.cy.ts
/// <reference types="cypress" />

// Define minimal types locally to avoid import issues
interface User {
  id: number;
  email: string;
  name: string;
}

interface AuthResponse {
  token: string;
  user?: User;
}

describe('Login Page', () => {
  beforeEach(() => {
    // Visit the login page before each test
    cy.visit('http://localhost:5173/login');
    // Wait for page to load fully
    cy.wait(1000);
  });

  it('displays login form with all elements', () => {
    // Verify all form elements are visible
    cy.get('h1').should('exist');
    cy.get('form').should('exist');
    cy.get('input[type="text"], input[type="email"], #email-field').should('exist');
    cy.get('input[type="password"], #password-field').should('exist');
    cy.get('button[type="submit"], button.login').should('exist');
  });

  it('displays error message when fields are empty', () => {
    // Click login with empty fields
    cy.get('button[type="submit"], button.login').click();

    // Should show error message - not checking specific text since it might be translated
    cy.get('.error-message, p[class*="error"]').should('be.visible');
  });

  it('handles login failure with invalid credentials', () => {
    // Intercept the login API call and mock a failed response
    cy.intercept('POST', '**/auth/login', {
      statusCode: 401,
      body: {
        message: 'Invalid credentials'
      }
    }).as('loginRequest');

    // Fill and submit the form
    cy.get('input[type="text"], input[type="email"], #email-field').type('wrong@example.com');
    cy.get('input[type="password"], #password-field').type('WrongPassword123!');
    cy.get('button[type="submit"], button.login').click();

    // Wait for the request
    cy.wait('@loginRequest');

    // Check error display
    cy.get('.error-message, p[class*="error"]').should('be.visible');
  });

  it('handles successful login with test user', () => {
    // Test user data
    const testUser: User = {
      id: 123,
      email: 'testuser@example.com',
      name: 'Test User'
    };

    // Mock successful login response
    cy.intercept('POST', '**/auth/login', {
      statusCode: 200,
      body: {
        token: 'fake-jwt-token',
        user: testUser
      } as AuthResponse
    }).as('loginRequest');

    // Mock successful profile fetch
    cy.intercept('GET', '**/auth/profile', {
      statusCode: 200,
      body: testUser
    }).as('profileRequest');

    // Fill and submit the form
    cy.get('input[type="text"], input[type="email"], #email-field').type(testUser.email);
    cy.get('input[type="password"], #password-field').type('TestPassword123!');
    cy.get('button[type="submit"], button.login').click();

    // Wait for the login request
    cy.wait('@loginRequest');

    // Now it should try to fetch the user profile
    cy.wait('@profileRequest');

    // Should redirect to home page
    cy.url().should('include', '/home');

    // Verify token is saved in localStorage
    cy.window().then((window) => {
      expect(window.localStorage.getItem('token')).to.eq('fake-jwt-token');
      expect(window.localStorage.getItem('userId')).to.eq('123');
    });
  });
});