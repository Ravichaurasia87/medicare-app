import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthenticationService } from '../../core/services/authentication.service';
import { CartApiService } from '../../core/services/cart-api.service';
import { getApiErrorMessage } from '../../core/services/api-request-state';

@Component({ selector: 'app-auth', standalone: true, imports: [CommonModule, FormsModule, RouterLink], templateUrl: './auth.component.html', styleUrl: './auth.component.css' })
export class AuthComponent {
  fullName = '';
  email = '';
  password = '';
  registering = false;
  loading = false;
  errorMessage = '';

  constructor(private readonly auth: AuthenticationService, private readonly cart: CartApiService, private readonly router: Router) {}

  submit(): void {
    this.loading = true; this.errorMessage = '';
    const request = this.registering
      ? this.auth.register({ fullName: this.fullName, email: this.email, password: this.password })
      : this.auth.login({ email: this.email, password: this.password });
    request.subscribe({
      next: () => { this.cart.getCart().subscribe({ error: () => this.cart.snapshot.set(null) }); this.loading = false; void this.router.navigate(['/medicine']); },
      error: (error: unknown) => { this.loading = false; this.errorMessage = getApiErrorMessage(error); }
    });
  }
}
