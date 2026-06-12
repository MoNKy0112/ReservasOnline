import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { RouterModule } from '@angular/router';
import { ReservationService } from '../../core/services/reservation.service';
import { ReservationResponse } from '../../core/models/reservation.models';

@Component({
  selector: 'app-reservation',
  standalone: true,
  imports: [
    CommonModule, MatCardModule, MatButtonModule,
    MatProgressSpinnerModule, RouterModule,
  ],
  templateUrl: './reservation.component.html',
})
export class ReservationComponent implements OnInit {
  private reservationService = inject(ReservationService);
  reservations: ReservationResponse[] = [];
  loading = true;

  ngOnInit(): void {
    this.loadReservations();
  }

  loadReservations(): void {
    this.loading = true;
    this.reservationService.getMyReservations().subscribe({
      next: (res) => {
        this.reservations = res;
        this.loading = false;
      },
      error: () => (this.loading = false),
    });
  }

  cancel(id: string): void {
    this.reservationService.cancel(id).subscribe({
      next: () => this.loadReservations(),
    });
  }
}
