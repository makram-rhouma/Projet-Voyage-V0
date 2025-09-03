import { bootstrapApplication } from '@angular/platform-browser';
import { provideRouter, Routes, withEnabledBlockingInitialNavigation } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideAnimations } from '@angular/platform-browser/animations';
import { AppComponent } from './app/app.component';
import { authInterceptor } from './app/core/auth/auth.interceptor';

import { authGuard } from './app/core/guards/auth.guard';

const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  { path: 'auth', loadChildren: () => import('./app/features/auth/auth.routes').then(m => m.AUTH_ROUTES) },
  { path: 'dashboard', canActivate: [authGuard], loadChildren: () => import('./app/features/dashboard/dashboard.routes').then(m => m.DASHBOARD_ROUTES) },
  { path: 'trips', canActivate: [authGuard], loadChildren: () => import('./app/features/trips/trips.routes').then(m => m.TRIPS_ROUTES) },
  { path: 'forum', canActivate: [authGuard], loadChildren: () => import('./app/features/forum/forum.routes').then(m => m.FORUM_ROUTES) },
  { path: '**', redirectTo: 'dashboard' }
];

bootstrapApplication(AppComponent, {
  providers: [
    provideRouter(routes, withEnabledBlockingInitialNavigation()),
    provideHttpClient(withInterceptors([authInterceptor])),
    provideAnimations(),
  ]
}).catch(err => console.error(err));
