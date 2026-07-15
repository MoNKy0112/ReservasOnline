import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatDividerModule } from '@angular/material/divider';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';
import { ResourceResponse, ScheduleResponse } from '../../../core/models/resource.models';

@Component({
  selector: 'app-resource-detail',
  standalone: true,
  imports: [
    CommonModule, RouterModule,
    MatCardModule, MatButtonModule, MatIconModule,
    MatChipsModule, MatProgressSpinnerModule, MatDividerModule,
  ],
  template: `
    <div class="container">
      <button mat-button routerLink="/admin" class="back-btn">
        <mat-icon>arrow_back</mat-icon> Volver
      </button>

      <div *ngIf="loading" class="loading"><mat-spinner diameter="40"></mat-spinner></div>

      <ng-container *ngIf="!loading && resource">
        <h1 class="page-title">{{ resource.name }}</h1>

        <mat-card class="detail-card">
          <mat-card-content>
            <div class="info-row">
              <span class="label">ID:</span>
              <span class="value mono">{{ resource.id }}</span>
            </div>
            <div class="info-row">
              <span class="label">Tipo:</span>
              <span class="value">{{ resource.type }}</span>
            </div>
            <div class="info-row">
              <span class="label">Descripción:</span>
              <span class="value">{{ resource.description || '—' }}</span>
            </div>
            <div class="info-row">
              <span class="label">Precio:</span>
              <span class="value">{{ resource.priceAmount | number:'1.0-0' }} {{ resource.priceCurrency }} / franja</span>
            </div>
            <div class="info-row">
              <span class="label">Estado:</span>
              <span class="value">
                <span [class.active]="resource.isActive" [class.suspended]="!resource.isActive">
                  {{ resource.isActive ? 'Activo' : 'Suspendido' }}
                </span>
              </span>
            </div>
            <div class="info-row">
              <span class="label">Creado por:</span>
              <span class="value mono">{{ resource.createdBy }}</span>
            </div>
            <div class="info-row">
              <span class="label">Creado el:</span>
              <span class="value">{{ resource.createdAt | date:'medium' }}</span>
            </div>
          </mat-card-content>
        </mat-card>

        <mat-card class="detail-card" *ngIf="resource.config">
          <mat-card-header><mat-card-title>Configuración</mat-card-title></mat-card-header>
          <mat-card-content>
            <div class="info-row">
              <span class="label">Duración de franja:</span>
              <span class="value">{{ resource.config.slotDurationMinutes }} min</span>
            </div>
            <div class="info-row">
              <span class="label">Política de sobrante:</span>
              <span class="value">{{ resource.config.remainderPolicy === 'AVAILABLE' ? 'Disponible' : 'Bloqueado' }}</span>
            </div>
          </mat-card-content>
        </mat-card>

        <mat-card class="detail-card" *ngIf="resource.schedule && resource.schedule.length > 0">
          <mat-card-header><mat-card-title>Horario Semanal</mat-card-title></mat-card-header>
          <mat-card-content>
            <div class="schedule-row" *ngFor="let s of resource.schedule">
              <span class="day-label">{{ dayName(s) }}</span>
              <span class="hours" *ngIf="!s.closed">{{ s.openTime }} — {{ s.closeTime }}</span>
              <span class="closed" *ngIf="s.closed">Cerrado</span>
            </div>
          </mat-card-content>
        </mat-card>
      </ng-container>
    </div>
  `,
  styles: [`
    .container { max-width: 700px; margin: 0 auto; }
    .back-btn { margin-bottom: 16px; }
    .page-title { margin-bottom: 24px; color: #333; }
    .loading { display: flex; justify-content: center; padding: 40px; }
    .detail-card { margin-bottom: 16px; }
    .info-row { display: flex; padding: 8px 0; border-bottom: 1px solid #f0f0f0; }
    .label { font-weight: 500; color: #666; min-width: 140px; }
    .value { color: #333; }
    .mono { font-family: monospace; font-size: 0.9em; }
    .active { color: #4caf50; font-weight: 500; }
    .suspended { color: #f44336; font-weight: 500; }
    .schedule-row { display: flex; padding: 8px 0; border-bottom: 1px solid #f0f0f0; }
    .day-label { font-weight: 500; color: #555; min-width: 120px; }
    .hours { color: #333; }
    .closed { color: #f44336; font-style: italic; }
  `],
})
export class ResourceDetailComponent implements OnInit {
  private http = inject(HttpClient);
  private route = inject(ActivatedRoute);

  resource: ResourceResponse | null = null;
  loading = true;

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id')!;
    this.http.get<ResourceResponse>(`${environment.apiUrl}/resources/${id}`).subscribe({
      next: (r) => { this.resource = r; this.loading = false; },
      error: () => this.loading = false,
    });
  }

  dayName(s: ScheduleResponse): string {
    const map: Record<string, string> = {
      MONDAY: 'Lunes', TUESDAY: 'Martes', WEDNESDAY: 'Miércoles',
      THURSDAY: 'Jueves', FRIDAY: 'Viernes', SATURDAY: 'Sábado', SUNDAY: 'Domingo',
    };
    return map[s.dayOfWeek] || s.dayOfWeek;
  }
}
