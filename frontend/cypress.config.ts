import { defineConfig } from 'cypress';

export default defineConfig({
  e2e: {
    baseUrl: process.env.CYPRESS_baseUrl || 'http://localhost:4200',
    supportFile: false,
    screenshotsFolder: 'cypress/screenshots',
    video: false,
  },
});
