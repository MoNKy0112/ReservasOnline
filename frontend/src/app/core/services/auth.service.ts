import { Injectable, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { LoginRequest, RegisterRequest, AuthResponse } from '../models/auth.models';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly TOKEN_KEY = 'auth_token';
  private readonly ROLE_KEY = 'auth_role';

  private tokenSignal = signal<string | null>(localStorage.getItem(this.TOKEN_KEY));
  private roleSignal = signal<string | null>(localStorage.getItem(this.ROLE_KEY));

  public isLoggedIn = computed(() => this.tokenSignal() !== null);
  public role = computed(() => this.roleSignal());
  public isAdmin = computed(() => this.roleSignal() === 'ADMIN');

  constructor(private http: HttpClient) {}

  login(data: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${environment.apiUrl}/auth/login`, data)
      .pipe(tap(res => { this.saveToken(res.accessToken); this.saveRole(res.role); }));
  }

  register(data: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${environment.apiUrl}/auth/register`, data)
      .pipe(tap(res => { this.saveToken(res.accessToken); this.saveRole(res.role); }));
  }

  logout(): void {
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.ROLE_KEY);
    this.tokenSignal.set(null);
    this.roleSignal.set(null);
  }

  getToken(): string | null {
    return this.tokenSignal();
  }

  private saveToken(token: string): void {
    localStorage.setItem(this.TOKEN_KEY, token);
    this.tokenSignal.set(token);
  }

  private saveRole(role: string): void {
    localStorage.setItem(this.ROLE_KEY, role);
    this.roleSignal.set(role);
  }
}
