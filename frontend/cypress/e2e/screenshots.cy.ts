describe('Screenshots - Voyages & Affaires', () => {
  it('Login page', () => {
    cy.visit('/auth/login');
    cy.screenshot('01-login');
  });

  it('Login and capture dashboard, trips, forum, chatbot', () => {
    cy.visit('/auth/login');
    cy.get('input[name="identifier"]').type('mr.admin@exemple.com');
    cy.get('input[name="password"]').type('Admin#2025');
    cy.contains('button', 'Se connecter').click();

    cy.url().should('include', '/dashboard');
    cy.screenshot('02-dashboard');

    cy.visit('/trips');
    cy.screenshot('03-trips');

    cy.visit('/forum');
    cy.screenshot('04-forum');

    // Open chatbot widget
    cy.get('button').contains('IA').click();
    cy.screenshot('05-chatbot');
  });
});
