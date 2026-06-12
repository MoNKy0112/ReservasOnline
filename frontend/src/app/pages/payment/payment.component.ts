import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { RouterModule, ActivatedRoute, Router } from '@angular/router';
import { PaymentService } from '../../core/services/payment.service';
import { ReservationService } from '../../core/services/reservation.service';
import { ReservationResponse } from '../../core/models/reservation.models';
import { CreatePaymentResponse } from '../../core/models/payment.models';

@Component({
  selector: 'app-payment',
  standalone: true,
  imports: [CommonModule, MatCardModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule, RouterModule],
  templateUrl: './payment.component.html',
})
export class PaymentComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private paymentService = inject(PaymentService);
  private reservationService = inject(ReservationService);

  reservation: ReservationResponse | null = null;
  loading = false;
  error = '';

  ngOnInit(): void {
    const reservationId = this.route.snapshot.paramMap.get('id');
    if (reservationId) {
      this.reservationService.getById(reservationId).subscribe({
        next: (res) => (this.reservation = res),
        error: () => (this.error = 'Error al cargar la reserva'),
      });
    }
  }

  pay(): void {
    if (!this.reservation) return;

    this.loading = true;
    this.error = '';

    this.paymentService.createPayment({
      reservationId: this.reservation.id,
      provider: 'EPAYCO',
      customerEmail: 'cliente@email.com',
    }).subscribe({
      next: (res: CreatePaymentResponse) => {
        this.openEpaycoCheckout(res);
      },
      error: (err) => {
        this.error = err.error?.message || 'Error al crear el pago';
        this.loading = false;
      },
    });
  }

  private openEpaycoCheckout(res: CreatePaymentResponse): void {
    const ePayco = (window as any).ePayco;
    if (!ePayco) {
      this.error = 'Error: SDK de ePayco no cargado';
      this.loading = false;
      return;
    }

    const checkout = ePayco.checkout.configure({
      sessionId: res.sessionId,
      type: 'onpage',
      test: res.test,
    });

    checkout.onCreated(() => {
      console.log('ePayco: Checkout abierto');
    });

    checkout.onErrors((errors: any) => {
      console.error('ePayco error:', errors);
      this.error = 'Error en el proceso de pago';
      this.loading = false;
    });

    checkout.onClosed(() => {
      console.log('ePayco: Checkout cerrado');
      this.router.navigate(['/reservation']);
    });

    checkout.open();
  }
}
