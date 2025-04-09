// cypress.config.js
import { defineConfig } from 'cypress'

export default defineConfig({
  e2e: {
    baseUrl: 'http://localhost:5173', // Your Vue dev server URL
    viewportWidth: 1280,
    viewportHeight: 720,
    supportFile: 'cypress/support/e2e.js',
    chromeWebSecurity: false,
    env: {
      apiUrl: 'http://localhost:8080' // Your backend API URL
    }
  },
})
