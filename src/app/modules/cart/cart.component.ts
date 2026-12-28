import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthenticationService } from '../../core/services/authentication.service';
import { CartApiService } from '../../core/services/cart-api.service';
import { getApiErrorMessage } from '../../core/services/api-request-state';
import { CartItemComponent } from '../../shared/cart-item/cart-item.component';

@Component({ selector: 'app-cart', standalone: true, imports: [CommonModule, RouterLink, CartItemComponent], templateUrl: './cart.component.html', styleUrl: './cart.component.css' })
export class CartComponent implements OnInit {
  readonly cart = inject(CartApiService);
  readonly auth = inject(AuthenticationService);
  loading = false;
  updating = false;
  errorMessage = '';

  ngOnInit(): void { if (this.auth.hasSession()) this.loadCart(); }
  loadCart(): void {
    this.loading = true; this.errorMessage = '';
    this.cart.getCart().subscribe({
      next: () => this.loading = false,
      error: (error: unknown) => { this.errorMessage = getApiErrorMessage(error); this.loading = false; }
    });
  }
  updateQuantity(medicineId: number, quantity: number): void {
    if (quantity < 1) { this.removeItem(medicineId); return; }
    this.updating = true;
    this.cart.updateQuantity(medicineId, quantity).subscribe({
      next: () => this.updating = false,
      error: (error: unknown) => { this.errorMessage = getApiErrorMessage(error); this.updating = false; }
    });
  }
  removeItem(medicineId: number): void {
    this.updating = true;
    this.cart.removeItem(medicineId).subscribe({
      next: () => this.updating = false,
      error: (error: unknown) => { this.errorMessage = getApiErrorMessage(error); this.updating = false; }
    });
  }
}
