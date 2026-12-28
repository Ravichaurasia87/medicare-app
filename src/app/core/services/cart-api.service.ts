import { computed, inject, Injectable, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { CartResponse } from './api-contracts';
import { ApiService } from './api.service';

@Injectable({ providedIn: 'root' })
export class CartApiService {
  private readonly api = inject(ApiService);
  readonly snapshot = signal<CartResponse | null>(null);
  readonly itemCount = computed(() => this.snapshot()?.itemCount ?? 0);
  readonly subtotal = computed(() => this.snapshot()?.subtotal ?? 0);
  readonly discountTotal = computed(() => this.snapshot()?.discountTotal ?? 0);
  readonly amountDue = computed(() => this.snapshot()?.amountDue ?? 0);

  getCart(): Observable<CartResponse> {
    return this.api.get<CartResponse>('cart').pipe(tap((cart) => this.snapshot.set(cart)));
  }
  addItem(medicineId: number, quantity: number): Observable<CartResponse> {
    return this.api.post<CartResponse>('cart/items', { medicineId, quantity }).pipe(tap((cart) => this.snapshot.set(cart)));
  }
  updateQuantity(medicineId: number, quantity: number): Observable<CartResponse> {
    return this.api.put<CartResponse>(`cart/items/${medicineId}`, { quantity }).pipe(tap((cart) => this.snapshot.set(cart)));
  }
  removeItem(medicineId: number): Observable<CartResponse> {
    return this.api.delete<CartResponse>(`cart/items/${medicineId}`).pipe(tap((cart) => this.snapshot.set(cart)));
  }
}
