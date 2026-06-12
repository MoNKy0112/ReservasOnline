import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CreateReservationRequest, ReservationResponse } from '../models/reservation.models';
import { AuthService } from './auth.service';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ReservationService {
  constructor(private http: HttpClient, private auth: AuthService) {}

  private get headers(): HttpHeaders {
    return new HttpHeaders({ Authorization: `Bearer ${this.auth.getToken()}` });
  }

  create(data: CreateReservationRequest): Observable<ReservationResponse> {
    return this.http.post<ReservationResponse>(`${environment.apiUrl}/reservations`, data, { headers: this.headers });
  }

  getById(id: string): Observable<ReservationResponse> {
    return this.http.get<ReservationResponse>(`${environment.apiUrl}/reservations/${id}`, { headers: this.headers });
  }

  getMyReservations(status?: string): Observable<ReservationResponse[]> {
    let url = `${environment.apiUrl}/reservations/my`;
    if (status) url += `?status=${status}`;
    return this.http.get<ReservationResponse[]>(url, { headers: this.headers });
  }

  cancel(id: string): Observable<ReservationResponse> {
    return this.http.post<ReservationResponse>(`${environment.apiUrl}/reservations/${id}/cancel`, {}, { headers: this.headers });
  }
}
