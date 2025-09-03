import { Routes } from '@angular/router';

export const TRIPS_ROUTES: Routes = [
  { path: '', loadComponent: () => import('./trips.view').then(m => m.TripsView) },
  { path: ':id', loadComponent: () => import('./trip-detail.view').then(m => m.TripDetailView) }
];
