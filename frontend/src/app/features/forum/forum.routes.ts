import { Routes } from '@angular/router';

export const FORUM_ROUTES: Routes = [
  { path: '', loadComponent: () => import('./forum.view').then(m => m.ForumView) }
];
