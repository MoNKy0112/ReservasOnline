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
  loading = true;
  error = '';
  firstSelectedIdx: number | null = null;
  lastSelectedIdx: number | null = null;

  ngOnInit(): void {
    this.resourceId = this.route.snapshot.paramMap.get('id') || '';
    this.loadAvailability();
  }

  get selectedStart(): SlotInfo | null {
    return this.firstSelectedIdx !== null ? this.slots[this.firstSelectedIdx] : null;
  }

  get selectedEnd(): SlotInfo | null {
    return this.lastSelectedIdx !== null ? this.slots[this.lastSelectedIdx] : null;
  }

  get isSelected(): boolean {
    return this.firstSelectedIdx !== null && this.lastSelectedIdx !== null;
  }

  get selectedSlotCount(): number {
    if (this.firstSelectedIdx === null || this.lastSelectedIdx === null) return 0;
    return this.lastSelectedIdx - this.firstSelectedIdx + 1;
  }

  isSlotSelected(index: number): boolean {
    if (this.firstSelectedIdx === null || this.lastSelectedIdx === null) return false;
    return index >= this.firstSelectedIdx && index <= this.lastSelectedIdx;
  }

  loadAvailability(): void {
    if (!this.resourceId) return;
    this.loading = true;
    this.firstSelectedIdx = null;
    this.lastSelectedIdx = null;
    const dateStr = this.selectedDate.toISOString().split('T')[0];

    this.resourceService.getAvailability(this.resourceId, dateStr, 'AVAILABLE').subscribe({
      next: (res) => {
        this.slots = res.slots;
        this.loading = false;
      },
      error: () => (this.loading = false),
    });
  }

  selectSlot(slot: SlotInfo, index: number): void {
    if (slot.status !== 'AVAILABLE') return;

    if (this.firstSelectedIdx === null) {
      this.firstSelectedIdx = index;
      this.lastSelectedIdx = index;
      return;
    }

    if (index === this.firstSelectedIdx && this.firstSelectedIdx === this.lastSelectedIdx) {
      this.firstSelectedIdx = null;
      this.lastSelectedIdx = null;
      return;
    }

    if (index >= this.firstSelectedIdx && this.areAllAvailable(this.firstSelectedIdx, index)) {
      this.lastSelectedIdx = index;
      return;
    }

    if (index < this.firstSelectedIdx && this.areAllAvailable(index, this.firstSelectedIdx)) {
      this.firstSelectedIdx = index;
      return;
    }

    this.firstSelectedIdx = index;
    this.lastSelectedIdx = index;
  }

  private areAllAvailable(from: number, to: number): boolean {
    for (let i = from; i <= to; i++) {
      if (this.slots[i].status !== 'AVAILABLE') return false;
    }
    return true;
  }

  reserve(): void {
    if (this.firstSelectedIdx === null || this.lastSelectedIdx === null) return;
    const dateStr = this.selectedDate.toISOString().split('T')[0];

    this.reservationService.create({
      resourceId: this.resourceId,
      date: dateStr,
      startTime: this.slots[this.firstSelectedIdx].startTime,
      endTime: this.slots[this.lastSelectedIdx].endTime,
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
