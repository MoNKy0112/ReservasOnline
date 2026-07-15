import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';
import { ResourceResponse, ScheduleResponse } from '../../../core/models/resource.models';

interface DayEntry {
  label: string;
  dayOfWeek: string;
  closed: boolean;
  openTime: string;
  closeTime: string;
}

@Component({
  selector: 'app-edit-resource',
  standalone: true,
  imports: [
    CommonModule, FormsModule, RouterModule,
    MatCardModule, MatButtonModule, MatFormFieldModule,
    MatInputModule, MatSelectModule, MatSlideToggleModule,
    MatProgressSpinnerModule, MatIconModule, MatSnackBarModule,
  ],
  template: `
    <div class="admin-container">
      <h1 class="page-title" *ngIf="!loading">Editar: {{ name }}</h1>
      <div *ngIf="loading" class="loading"><mat-spinner diameter="40"></mat-spinner></div>

      <mat-card class="form-card" *ngIf="!loading">
        <mat-card-content>
          <form #resourceForm="ngForm">
            <div class="section-title">Información básica</div>

            <mat-form-field appearance="fill" class="full-width">
              <mat-label>Nombre del recurso *</mat-label>
              <input matInput [(ngModel)]="name" name="name" required placeholder="Ej: Cancha de fútbol #1">
            </mat-form-field>

            <mat-form-field appearance="fill" class="full-width">
              <mat-label>Descripción</mat-label>
              <textarea matInput [(ngModel)]="description" name="description" rows="3" placeholder="Descripción opcional del recurso"></textarea>
            </mat-form-field>

            <div class="form-row">
              <mat-form-field appearance="fill">
                <mat-label>Tipo *</mat-label>
                <mat-select [(ngModel)]="type" name="type" required>
                  <mat-option *ngFor="let t of resourceTypes" [value]="t.value">{{ t.label }}</mat-option>
                </mat-select>
              </mat-form-field>
            </div>

            <div class="section-title">Precio</div>

            <div class="form-row">
              <mat-form-field appearance="fill">
                <mat-label>Precio por franja *</mat-label>
                <input matInput type="number" [(ngModel)]="priceAmount" name="priceAmount" required min="0" placeholder="0">
              </mat-form-field>

              <mat-form-field appearance="fill">
                <mat-label>Moneda</mat-label>
                <input matInput [(ngModel)]="currency" name="currency" placeholder="COP">
              </mat-form-field>
            </div>

            <div class="section-title">
              <mat-slide-toggle [(ngModel)]="enableSchedule" name="enableSchedule">
                Configurar horario semanal
              </mat-slide-toggle>
            </div>

            <div *ngIf="enableSchedule">
              <mat-form-field appearance="fill" class="full-width" style="margin-top: 8px;">
                <mat-label>Duración de cada franja (minutos)</mat-label>
                <input matInput type="number" [(ngModel)]="slotDuration" name="slotDuration" min="15" step="15" required>
              </mat-form-field>

              <div class="schedule-grid">
                <div class="day-row" *ngFor="let day of days">
                  <div class="day-label">{{ day.label }}</div>
                  <mat-slide-toggle [(ngModel)]="day.closed" [name]="'closed_' + day.dayOfWeek">
                    {{ day.closed ? 'Cerrado' : 'Abierto' }}
                  </mat-slide-toggle>
                  <div class="time-fields" *ngIf="!day.closed">
                    <mat-form-field appearance="fill">
                      <mat-label>Apertura</mat-label>
                      <input matInput type="time" [(ngModel)]="day.openTime" [name]="'open_' + day.dayOfWeek">
                    </mat-form-field>
                    <mat-form-field appearance="fill">
                      <mat-label>Cierre</mat-label>
                      <input matInput type="time" [(ngModel)]="day.closeTime" [name]="'close_' + day.dayOfWeek">
                    </mat-form-field>
                  </div>
                </div>
              </div>
            </div>

            <div class="actions">
              <a mat-button routerLink="/my-resources">Cancelar</a>
              <button mat-raised-button color="primary" (click)="submit()" [disabled]="loading">
                <mat-icon *ngIf="loading">sync</mat-icon>
                {{ loading ? 'Guardando...' : 'Guardar cambios' }}
              </button>
            </div>
          </form>
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [`
    .admin-container { max-width: 780px; margin: 0 auto; }
    .page-title { margin-bottom: 24px; color: #333; }
    .section-title { font-size: 1.1em; font-weight: 500; color: #555; margin: 24px 0 12px; padding-bottom: 8px; border-bottom: 1px solid #e0e0e0; }
    .form-row { display: flex; gap: 16px; flex-wrap: wrap; }
    .form-row mat-form-field { flex: 1; min-width: 200px; }
    .day-row { display: flex; align-items: center; gap: 12px; padding: 12px; border-bottom: 1px solid #f0f0f0; }
    .day-row .day-label { min-width: 100px; font-weight: 500; }
    .day-row .time-fields { display: flex; gap: 8px; flex: 1; }
    .day-row .time-fields mat-form-field { flex: 1; }
    .actions { margin-top: 32px; display: flex; gap: 12px; justify-content: flex-end; flex-wrap: wrap; }
    .loading { display: flex; justify-content: center; padding: 40px; }
  `],
})
export class EditResourceComponent implements OnInit {
  private http = inject(HttpClient);
  private route = inject(ActivatedRoute);
  private snackBar = inject(MatSnackBar);

  resourceId = '';
  name = '';
  description = '';
  type: 'COURT' | 'ROOM' | 'SERVICE' = 'COURT';
  priceAmount: number | null = null;
  currency = 'COP';
  enableSchedule = false;
  slotDuration = 60;
  remainderPolicy: 'AVAILABLE' | 'BLOCKED' = 'BLOCKED';
  loading = true;

  days: DayEntry[] = [
    { label: 'Lunes', dayOfWeek: 'MONDAY', closed: false, openTime: '08:00', closeTime: '20:00' },
    { label: 'Martes', dayOfWeek: 'TUESDAY', closed: false, openTime: '08:00', closeTime: '20:00' },
    { label: 'Miércoles', dayOfWeek: 'WEDNESDAY', closed: false, openTime: '08:00', closeTime: '20:00' },
    { label: 'Jueves', dayOfWeek: 'THURSDAY', closed: false, openTime: '08:00', closeTime: '20:00' },
    { label: 'Viernes', dayOfWeek: 'FRIDAY', closed: false, openTime: '08:00', closeTime: '20:00' },
    { label: 'Sábado', dayOfWeek: 'SATURDAY', closed: false, openTime: '10:00', closeTime: '18:00' },
    { label: 'Domingo', dayOfWeek: 'SUNDAY', closed: true, openTime: '08:00', closeTime: '14:00' },
  ];

  resourceTypes = [
    { value: 'COURT', label: 'Cancha' },
    { value: 'ROOM', label: 'Salón' },
    { value: 'SERVICE', label: 'Servicio' },
  ];

  ngOnInit(): void {
    this.resourceId = this.route.snapshot.paramMap.get('id')!;
    this.http.get<ResourceResponse>(`${environment.apiUrl}/resources/${this.resourceId}`).subscribe({
      next: (r) => {
        this.name = r.name;
        this.description = r.description;
        this.type = r.type as any;
        this.priceAmount = r.priceAmount;
        this.currency = r.priceCurrency;

        if (r.config) {
          this.slotDuration = r.config.slotDurationMinutes;
          this.remainderPolicy = r.config.remainderPolicy;
          this.enableSchedule = true;
        }

        if (r.schedule && r.schedule.length > 0) {
          this.days = r.schedule.map((s: ScheduleResponse) => ({
            label: this.dayLabel(s.dayOfWeek),
            dayOfWeek: s.dayOfWeek,
            closed: s.closed,
            openTime: s.openTime || '08:00',
            closeTime: s.closeTime || '20:00',
          }));
        }

        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.snackBar.open('Error al cargar el recurso', 'Cerrar', { duration: 4000 });
      },
    });
  }

  private dayLabel(dow: string): string {
    const map: Record<string, string> = {
      MONDAY: 'Lunes', TUESDAY: 'Martes', WEDNESDAY: 'Miércoles',
      THURSDAY: 'Jueves', FRIDAY: 'Viernes', SATURDAY: 'Sábado', SUNDAY: 'Domingo',
    };
    return map[dow] || dow;
  }

  submit(): void {
    if (!this.name.trim() || !this.type || this.priceAmount === null || this.priceAmount <= 0) {
      this.snackBar.open('Completa los campos obligatorios: nombre, tipo y precio.', 'Cerrar', { duration: 4000 });
      return;
    }

    this.loading = true;
    const body: any = {
      name: this.name.trim(),
      description: this.description.trim() || undefined,
      type: this.type,
      pricePerSlot: {
        amount: this.priceAmount,
        currency: this.currency || 'COP',
      },
    };

    this.http.patch<ResourceResponse>(`${environment.apiUrl}/my/resources/${this.resourceId}`, body).subscribe({
      next: () => {
        if (this.enableSchedule) {
          const scheduleEntries = this.days.map(d => ({
            dayOfWeek: d.dayOfWeek,
            openTime: d.closed ? null : d.openTime,
            closeTime: d.closed ? null : d.closeTime,
            closed: d.closed,
          }));

          this.http.patch(`${environment.apiUrl}/my/resources/${this.resourceId}/config`, {
            slotDurationMinutes: this.slotDuration,
            remainderPolicy: this.remainderPolicy,
            weeklySchedule: scheduleEntries,
          }).subscribe({
            next: () => {
              this.loading = false;
              this.snackBar.open('Recurso actualizado exitosamente.', 'Cerrar', { duration: 4000 });
            },
            error: (err) => {
              this.loading = false;
              const msg = err.error?.message || err.error?.error || 'Error al actualizar la configuración';
              this.snackBar.open(msg, 'Cerrar', { duration: 6000 });
            },
          });
        } else {
          this.loading = false;
          this.snackBar.open('Recurso actualizado exitosamente.', 'Cerrar', { duration: 4000 });
        }
      },
      error: (err) => {
        this.loading = false;
        const msg = err.error?.message || err.error?.error || 'Error al actualizar el recurso';
        this.snackBar.open(msg, 'Cerrar', { duration: 6000 });
      },
    });
  }
}
