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
    path: 'my-resources',
    loadComponent: () => import('./pages/admin/dashboard/admin-dashboard.component').then(m => m.AdminDashboardComponent),
  },
  {
    path: 'my-resources/create',
    loadComponent: () => import('./pages/admin/resources/admin-resources.component').then(m => m.AdminResourcesComponent),
  },
  {
    path: 'my-resources/:id/edit',
    loadComponent: () => import('./pages/my-resources/edit-resource/edit-resource.component').then(m => m.EditResourceComponent),
  },
  {
    path: 'admin',
    loadComponent: () => import('./pages/admin/admin-all-resources/admin-all-resources.component').then(m => m.AdminAllResourcesComponent),
  },
  {
    path: 'admin/resources/:id',
    loadComponent: () => import('./pages/admin/resource-detail/resource-detail.component').then(m => m.ResourceDetailComponent),
  },
  {
    path: 'login',
    loadComponent: () => import('./pages/login/login.component').then(m => m.LoginComponent),
  },
];
