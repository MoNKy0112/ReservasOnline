import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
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

interface DayEntry {
  label: string;
  dayOfWeek: string;
  closed: boolean;
  openTime: string;
  closeTime: string;
}

@Component({
  selector: 'app-admin-resources',
  standalone: true,
  imports: [
    CommonModule, FormsModule, RouterModule,
    MatCardModule, MatButtonModule, MatFormFieldModule,
    MatInputModule, MatSelectModule, MatSlideToggleModule,
    MatProgressSpinnerModule, MatIconModule, MatSnackBarModule,
  ],
  templateUrl: './admin-resources.component.html',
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
    .form-card { }
    .schedule-grid { margin-top: 8px; }
  `],
})
export class AdminResourcesComponent {
  private http = inject(HttpClient);
  private snackBar = inject(MatSnackBar);

  name = '';
  description = '';
  type: 'COURT' | 'ROOM' | 'SERVICE' = 'COURT';
  priceAmount: number | null = null;
  currency = 'COP';
  enableSchedule = false;
  slotDuration = 60;
  remainderPolicy: 'AVAILABLE' | 'BLOCKED' = 'BLOCKED';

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

  loading = false;

  get remainders(): { day: string; remainder: number; totalMinutes: number }[] {
    return this.days
      .filter(d => !d.closed && this.enableSchedule)
      .map(d => {
        const open = this.parseTime(d.openTime);
        const close = this.parseTime(d.closeTime);
        if (open === null || close === null || close <= open) return null;
        const totalMin = close - open;
        const remainder = totalMin % this.slotDuration;
        return { day: d.label, remainder, totalMinutes: totalMin };
      })
      .filter((r): r is { day: string; remainder: number; totalMinutes: number } => r !== null && r.remainder > 0);
  }

  private parseTime(t: string): number | null {
    const parts = t.split(':');
    if (parts.length !== 2) return null;
    return parseInt(parts[0]) * 60 + parseInt(parts[1]);
  }

  private timeToStr(minutes: number): string {
    const h = Math.floor(minutes / 60);
    const m = minutes % 60;
    return `${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}`;
  }

  submit(): void {
    if (!this.name.trim() || !this.type || this.priceAmount === null || this.priceAmount <= 0) {
      this.snackBar.open('Completa los campos obligatorios: nombre, tipo y precio.', 'Cerrar', { duration: 4000 });
      return;
    }

    const remainders = this.remainders;
    if (remainders.length > 0) {
      const detail = remainders.map(r =>
        `${r.day}: ${this.timeToStr(r.totalMinutes)} min totales — sobran ${r.remainder} min`
      ).join('\n');

      const sb = this.snackBar.open(
        `Quedan espacios sin cubrir:\n${detail}`,
        this.remainderPolicy === 'AVAILABLE' ? 'Dejar disponible' : 'Bloquear',
        { duration: 10000, verticalPosition: 'top' }
      );

      sb.onAction().subscribe(() => {
        this.sendRequest();
      });

      sb.afterDismissed().subscribe(() => {
        if (this.remainders.length > 0 && !this.loading) {
          const sb2 = this.snackBar.open(
            'Puedes cambiar la política o ajustar los horarios.',
            'Cambiar política',
            { duration: 6000, verticalPosition: 'top' }
          );
          sb2.onAction().subscribe(() => {
            this.remainderPolicy = this.remainderPolicy === 'AVAILABLE' ? 'BLOCKED' : 'AVAILABLE';
            this.submit();
          });
        }
      });
      return;
    }

    this.sendRequest();
  }

  private sendRequest(): void {
    this.loading = true;

    const scheduleEntries = this.days.map(d => ({
      dayOfWeek: d.dayOfWeek,
      openTime: d.closed ? null : d.openTime,
      closeTime: d.closed ? null : d.closeTime,
      closed: d.closed,
    }));

    const body: any = {
      name: this.name.trim(),
      description: this.description.trim() || undefined,
      type: this.type,
      pricePerSlot: {
        amount: this.priceAmount!,
        currency: this.currency || 'COP',
      },
    };

    if (this.enableSchedule) {
      body.scheduleConfig = {
        slotDurationMinutes: this.slotDuration,
        remainderPolicy: this.remainderPolicy,
        weeklySchedule: scheduleEntries,
      };
    }

    this.http.post(`${environment.apiUrl}/my/resources`, body).subscribe({
      next: () => {
        this.loading = false;
        this.snackBar.open(`Recurso "${this.name}" creado exitosamente.`, 'Cerrar', { duration: 4000, verticalPosition: 'top' });
        this.resetForm();
      },
      error: (err) => {
        this.loading = false;
        const msg = err.error?.message || err.error?.error || `Error ${err.status}: no se pudo crear el recurso.`;
        this.snackBar.open(msg, 'Cerrar', { duration: 6000, verticalPosition: 'top' });
      },
    });
  }

  resetForm(): void {
    this.name = '';
    this.description = '';
    this.type = 'COURT';
    this.priceAmount = null;
    this.currency = 'COP';
    this.enableSchedule = false;
    this.slotDuration = 60;
    this.remainderPolicy = 'BLOCKED';
    this.days = [
      { label: 'Lunes', dayOfWeek: 'MONDAY', closed: false, openTime: '08:00', closeTime: '20:00' },
      { label: 'Martes', dayOfWeek: 'TUESDAY', closed: false, openTime: '08:00', closeTime: '20:00' },
      { label: 'Miércoles', dayOfWeek: 'WEDNESDAY', closed: false, openTime: '08:00', closeTime: '20:00' },
      { label: 'Jueves', dayOfWeek: 'THURSDAY', closed: false, openTime: '08:00', closeTime: '20:00' },
      { label: 'Viernes', dayOfWeek: 'FRIDAY', closed: false, openTime: '08:00', closeTime: '20:00' },
      { label: 'Sábado', dayOfWeek: 'SATURDAY', closed: false, openTime: '10:00', closeTime: '18:00' },
      { label: 'Domingo', dayOfWeek: 'SUNDAY', closed: true, openTime: '08:00', closeTime: '14:00' },
    ];
  }
}
