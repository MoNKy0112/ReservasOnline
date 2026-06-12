import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ResourceService } from '../../core/services/resource.service';
import { ReservationService } from '../../core/services/reservation.service';
import { SlotInfo } from '../../core/models/resource.models';

@Component({
  selector: 'app-availability',
  standalone: true,
  imports: [
    CommonModule, FormsModule, MatCardModule, MatButtonModule,
    MatProgressSpinnerModule, MatFormFieldModule, MatInputModule,
    MatDatepickerModule, MatNativeDateModule,
  ],
  templateUrl: './availability.component.html',
})
export class AvailabilityComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private resourceService = inject(ResourceService);
  private reservationService = inject(ReservationService);

  resourceId = '';
  selectedDate: Date = new Date();
  slots: SlotInfo[] = [];
  selectedSlot: SlotInfo | null = null;
  loading = true;
  error = '';

  ngOnInit(): void {
    this.resourceId = this.route.snapshot.paramMap.get('id') || '';
    this.loadAvailability();
  }

  loadAvailability(): void {
    if (!this.resourceId) return;
    this.loading = true;
    this.selectedSlot = null;
    const dateStr = this.selectedDate.toISOString().split('T')[0];

    this.resourceService.getAvailability(this.resourceId, dateStr, 'AVAILABLE').subscribe({
      next: (res) => {
        this.slots = res.slots;
        this.loading = false;
      },
      error: () => (this.loading = false),
    });
  }

  selectSlot(slot: SlotInfo): void {
    if (slot.status === 'AVAILABLE') {
      this.selectedSlot = this.selectedSlot === slot ? null : slot;
    }
  }

  reserve(): void {
    if (!this.selectedSlot) return;
    const dateStr = this.selectedDate.toISOString().split('T')[0];

    this.reservationService.create({
      resourceId: this.resourceId,
      date: dateStr,
      startTime: this.selectedSlot.startTime,
      endTime: this.selectedSlot.endTime,
    }).subscribe({
      next: (res) => this.router.navigate(['/payment', res.id]),
      error: (err) => {
        const body = err.error;
        if (typeof body === 'string') {
          this.error = body;
        } else if (body?.message) {
          this.error = body.message;
        } else {
          this.error = `Error ${err.status}: no se pudo completar la reserva`;
        }
      },
    });
  }
}
