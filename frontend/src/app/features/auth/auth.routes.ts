import { Routes } from '@angular/router';

export const AUTH_ROUTES: Routes = [
  { path: 'login', loadComponent: () => import('./login.component').then(m => m.LoginComponent) },
  { path: 'register-company', loadComponent: () => import('./register-company.component').then(m => m.RegisterCompanyComponent) },
  { path: 'accept-invite', loadComponent: () => import('./accept-invite.component').then(m => m.AcceptInviteComponent) },
];
