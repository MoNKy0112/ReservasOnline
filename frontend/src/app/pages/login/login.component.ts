import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    CommonModule, FormsModule, MatCardModule, MatButtonModule,
    MatFormFieldModule, MatInputModule,
  ],
  templateUrl: './login.component.html',
})
export class LoginComponent {
  private auth = inject(AuthService);
  private router = inject(Router);

  isRegister = false;
  email = '';
  password = '';
  fullName = '';
  loading = false;
  error = '';

  toggleMode(): void {
    this.isRegister = !this.isRegister;
    this.error = '';
  }

  submit(): void {
    this.loading = true;
    this.error = '';

    const action = this.isRegister
      ? this.auth.register({ email: this.email, password: this.password, fullName: this.fullName })
      : this.auth.login({ email: this.email, password: this.password });

    action.subscribe({
      next: () => {
        this.loading = false;
        this.router.navigate(['/resources']);
      },
      error: (err) => {
        this.error = err.error?.message || 'Error de autenticación';
        this.loading = false;
      },
    });
  }

  quickLogin(email: string, password: string): void {
    this.email = email;
    this.password = password;
    this.isRegister = false;
    this.submit();
  }
}
