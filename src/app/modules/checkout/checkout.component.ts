import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthenticationService } from '../../core/services/authentication.service';
import { CartApiService } from '../../core/services/cart-api.service';
import { CreateOrderRequest, DeliveryAddressRequest } from '../../core/services/api-contracts';
import { getApiErrorMessage } from '../../core/services/api-request-state';
import { OrdersApiService } from '../../core/services/orders-api.service';

interface DeliveryAddress extends DeliveryAddressRequest { id: number; }

@Component({ selector: 'app-checkout', standalone: true, imports: [CommonModule, FormsModule, RouterLink], templateUrl: './checkout.component.html', styleUrl: './checkout.component.css' })
export class CheckoutComponent implements OnInit {
  readonly cart = inject(CartApiService);
  readonly auth = inject(AuthenticationService);
  private readonly ordersApi = inject(OrdersApiService);
  addresses: DeliveryAddress[] = [];
  selectedAddressId: number | null = null;
  readonly paymentMethod: CreateOrderRequest['paymentMethod'] = 'cod';
  showAddressForm = true;
  loadingCart = false;
  placingOrder = false;
  errorMessage = '';
  orderPlaced = false;
  orderNumber = '';
  addressDraft: DeliveryAddressRequest = { label: 'Home', recipient: '', phone: '', line: '', city: '', postalCode: '' };

  get selectedAddress(): DeliveryAddress | undefined {
    return this.addresses.find((address) => address.id === this.selectedAddressId);
  }

  ngOnInit(): void {
    if (!this.auth.hasSession()) return;
    this.loadingCart = true;
    this.cart.getCart().subscribe({
      next: () => this.loadingCart = false,
      error: (error: unknown) => { this.errorMessage = getApiErrorMessage(error); this.loadingCart = false; }
    });
  }

  saveAddress(): void {
    const address: DeliveryAddress = { ...this.addressDraft, id: Date.now() };
    this.addresses = [...this.addresses, address];
    this.selectedAddressId = address.id;
    this.showAddressForm = false;
    this.addressDraft = { label: 'Home', recipient: '', phone: '', line: '', city: '', postalCode: '' };
  }

  confirmOrder(): void {
    if (!this.selectedAddress || !this.cart.snapshot()?.items.length || this.placingOrder) return;
    const address = this.selectedAddress;
    const request: CreateOrderRequest = {
      address: { label: address.label, recipient: address.recipient, phone: address.phone, line: address.line, city: address.city, postalCode: address.postalCode },
      paymentMethod: this.paymentMethod
    };
    this.placingOrder = true; this.errorMessage = '';
    this.ordersApi.placeOrder(request).subscribe({
      next: (order) => { this.orderNumber = order.orderNumber; this.orderPlaced = true; this.placingOrder = false; this.cart.snapshot.set(null); },
      error: (error: unknown) => { this.errorMessage = getApiErrorMessage(error); this.placingOrder = false; }
    });
  }
}
