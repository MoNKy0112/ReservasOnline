import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatTabsModule } from '@angular/material/tabs';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatChipsModule } from '@angular/material/chips';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';
import { ResourceResponse } from '../../../core/models/resource.models';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [
    CommonModule, RouterModule,
    MatTabsModule, MatCardModule, MatButtonModule, MatIconModule,
    MatTableModule, MatChipsModule, MatProgressSpinnerModule, MatSnackBarModule, MatTooltipModule,
  ],
  templateUrl: './admin-dashboard.component.html',
  styles: [`
    .dashboard-container { max-width: 1000px; margin: 0 auto; }
    .page-title { margin-bottom: 24px; color: #333; }
    .header-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
    .resource-table { width: 100%; }
    .status-active { color: #4caf50; }
    .status-suspended { color: #f44336; }
    .actions-cell { display: flex; gap: 4px; }
    .empty-state { text-align: center; padding: 40px; color: #666; }
    .section-card { margin-top: 16px; }
  `],
})
export class AdminDashboardComponent implements OnInit {
  private http = inject(HttpClient);
  private snackBar = inject(MatSnackBar);

  resources: ResourceResponse[] = [];
  loading = true;
  selectedTabIndex = 0;

  displayedColumns = ['name', 'type', 'price', 'status', 'actions'];

  ngOnInit(): void {
    this.loadResources();
  }

  loadResources(): void {
    this.loading = true;
    this.http.get<ResourceResponse[]>(`${environment.apiUrl}/my/resources`).subscribe({
      next: (res) => {
        this.resources = res;
        this.loading = false;
      },
      error: () => this.loading = false,
    });
  }

  toggleSuspend(resource: ResourceResponse): void {
    this.http.patch<ResourceResponse>(`${environment.apiUrl}/my/resources/${resource.id}/suspend`, {}).subscribe({
      next: (updated) => {
        const idx = this.resources.findIndex(r => r.id === resource.id);
        if (idx >= 0) this.resources[idx] = updated;
        const action = updated.isActive ? 'activado' : 'suspendido';
        this.snackBar.open(`Recurso "${updated.name}" ${action}`, 'Cerrar', { duration: 3000 });
      },
      error: () => {
        this.snackBar.open('Error al cambiar estado del recurso', 'Cerrar', { duration: 3000 });
      },
    });
  }

  deleteResource(resource: ResourceResponse): void {
    this.http.delete(`${environment.apiUrl}/my/resources/${resource.id}`).subscribe({
      next: () => {
        const idx = this.resources.findIndex(r => r.id === resource.id);
        if (idx >= 0) {
          this.resources[idx] = { ...this.resources[idx], isActive: false };
        }
        this.snackBar.open(
          `"${resource.name}" suspendido (la eliminación definitiva estará disponible próximamente)`,
          'Cerrar', { duration: 5000 }
        );
      },
      error: () => {
        this.snackBar.open('Error al procesar la solicitud', 'Cerrar', { duration: 3000 });
      },
    });
  }
}
