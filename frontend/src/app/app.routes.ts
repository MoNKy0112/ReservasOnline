import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    redirectTo: '/resources',
    pathMatch: 'full',
  },
  {
    path: 'resources',
    loadComponent: () => import('./pages/resource-list/resource-list.component').then(m => m.ResourceListComponent),
  },
  {
    path: 'resources/:id/availability',
    loadComponent: () => import('./pages/availability/availability.component').then(m => m.AvailabilityComponent),
  },
  {
    path: 'reservation',
    loadComponent: () => import('./pages/reservation/reservation.component').then(m => m.ReservationComponent),
  },
  {
    path: 'payment/response',
    loadComponent: () => import('./pages/payment/response/response.component').then(m => m.ResponseComponent),
  },
  {
    path: 'payment/:id',
    loadComponent: () => import('./pages/payment/payment.component').then(m => m.PaymentComponent),
  },
  {
    path: 'login',
    loadComponent: () => import('./pages/login/login.component').then(m => m.LoginComponent),
  },
];

