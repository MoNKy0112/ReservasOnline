import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatRippleModule } from '@angular/material/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';
import { ResourceResponse } from '../../../core/models/resource.models';

@Component({
  selector: 'app-admin-all-resources',
  standalone: true,
  imports: [
    CommonModule, RouterModule,
    MatCardModule, MatButtonModule, MatIconModule,
    MatTableModule, MatProgressSpinnerModule, MatTooltipModule, MatRippleModule,
  ],
  template: `
    <div class="container">
      <h1 class="page-title">Todos los Recursos</h1>
      <p class="subtitle">Vista global de todos los recursos registrados en la plataforma (solo lectura)</p>

      <div *ngIf="loading" class="loading"><mat-spinner diameter="40"></mat-spinner></div>

      <div *ngIf="!loading && resources.length > 0" class="section-card">
        <table mat-table [dataSource]="resources" class="resource-table">
          <ng-container matColumnDef="name">
            <th mat-header-cell *matHeaderCellDef> Nombre </th>
            <td mat-cell *matCellDef="let r">
              {{ r.name }}
              <span *ngIf="!r.isActive" class="status-suspended"> (suspendido)</span>
            </td>
          </ng-container>

          <ng-container matColumnDef="type">
            <th mat-header-cell *matHeaderCellDef> Tipo </th>
            <td mat-cell *matCellDef="let r"> {{ r.type }} </td>
          </ng-container>

          <ng-container matColumnDef="price">
            <th mat-header-cell *matHeaderCellDef> Precio </th>
            <td mat-cell *matCellDef="let r"> \${{ r.priceAmount | number:'1.0-0' }} {{ r.priceCurrency }} </td>
          </ng-container>

          <ng-container matColumnDef="status">
            <th mat-header-cell *matHeaderCellDef> Estado </th>
            <td mat-cell *matCellDef="let r">
              <span [class.status-active]="r.isActive" [class.status-suspended]="!r.isActive">
                {{ r.isActive ? 'Activo' : 'Suspendido' }}
              </span>
            </td>
          </ng-container>

          <tr mat-header-row *matHeaderRowDef="displayedColumns"></tr>
          <tr mat-row *matRowDef="let row; columns: displayedColumns;" class="clickable-row"
              [routerLink]="['/admin/resources', row.id]"
              mat-ripple></tr>
        </table>
      </div>

      <div *ngIf="!loading && resources.length === 0" class="empty-state">
        <p>No hay recursos registrados en la plataforma.</p>
      </div>
    </div>
  `,
  styles: [`
    .container { max-width: 1000px; margin: 0 auto; padding: 24px; }
    .page-title { margin-bottom: 4px; color: #333; }
    .subtitle { color: #666; margin-bottom: 24px; font-size: 14px; }
    .resource-table { width: 100%; }
    .status-active { color: #4caf50; font-weight: 500; }
    .status-suspended { color: #f44336; font-weight: 500; }
    .empty-state { text-align: center; padding: 40px; color: #666; }
    .section-card { margin-top: 16px; }
    .loading { display: flex; justify-content: center; padding: 40px; }
    .clickable-row { cursor: pointer; }
    .clickable-row:hover { background: #f5f5f5; }
  `],
})
export class AdminAllResourcesComponent implements OnInit {
  private http = inject(HttpClient);

  resources: ResourceResponse[] = [];
  loading = true;
  displayedColumns = ['name', 'type', 'price', 'status'];

  ngOnInit(): void {
    this.http.get<ResourceResponse[]>(`${environment.apiUrl}/admin/resources`).subscribe({
      next: (res) => { this.resources = res; this.loading = false; },
      error: () => this.loading = false,
    });
  }
}
