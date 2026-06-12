import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';

@Component({
  selector: 'app-payment-response',
  standalone: true,
  imports: [CommonModule, RouterModule, MatCardModule, MatIconModule, MatButtonModule],
  template: `
    <div class="response-container">
      <mat-card *ngIf="!loading">
        <mat-card-header>
          <mat-card-title>
            <mat-icon [color]="isApproved ? 'primary' : 'warn'" class="result-icon">
              {{ isApproved ? 'check_circle' : 'info' }}
            </mat-icon>
            {{ isApproved ? 'Pago exitoso' : 'Pago recibido' }}
          </mat-card-title>
        </mat-card-header>
        <mat-card-content>
          <div *ngIf="refPayco" class="info-row">
            <strong>Referencia ePayco:</strong> {{ refPayco }}
          </div>
          <div class="warning">
            <mat-icon>info</mat-icon>
            <span>
              Esta página es solo una referencia. El estado final se actualizará cuando el servidor procese la confirmación.
            </span>
          </div>
        </mat-card-content>
        <mat-card-actions>
          <a mat-raised-button color="primary" routerLink="/reservation">
            Ver mis reservas
          </a>
        </mat-card-actions>
      </mat-card>

      <mat-card *ngIf="loading">
        <mat-card-content>
          <p>Cargando información del pago...</p>
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [`
    .response-container { max-width: 500px; margin: 40px auto; }
    .result-icon { font-size: 48px; width: 48px; height: 48px; display: block; margin: 0 auto 16px; }
    .info-row { margin: 12px 0; }
    .warning { display: flex; align-items: center; gap: 8px; margin-top: 16px; padding: 12px; background: #fff3e0; border-radius: 4px; font-size: 0.85em; color: #e65100; }
  `],
})
export class ResponseComponent implements OnInit {
  private route = inject(ActivatedRoute);

  refPayco = '';
  isApproved = false;
  loading = true;

  ngOnInit(): void {
    this.route.queryParams.subscribe(params => {
      this.refPayco = params['ref_payco'] || '';
      const response = params['x_response'] || '';
      this.isApproved = response === 'Aceptada';
      this.loading = false;
    });
  }
}
