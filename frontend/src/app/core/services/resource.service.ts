import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ResourceResponse, AvailabilityResponse } from '../models/resource.models';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ResourceService {
  constructor(private http: HttpClient) {}

  getAll(): Observable<ResourceResponse[]> {
    return this.http.get<ResourceResponse[]>(`${environment.apiUrl}/resources`);
  }

  getById(id: string): Observable<ResourceResponse> {
    return this.http.get<ResourceResponse>(`${environment.apiUrl}/resources/${id}`);
  }

  getAvailability(id: string, date: string, status?: string): Observable<AvailabilityResponse> {
    let url = `${environment.apiUrl}/resources/${id}/availability?date=${date}`;
    if (status) url += `&status=${status}`;
    return this.http.get<AvailabilityResponse>(url);
  }
}
