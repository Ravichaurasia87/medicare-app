import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { getApiErrorMessage } from '../../core/services/api-request-state';
import { OrdersApiService } from '../../core/services/orders-api.service';
import { OrderResponse } from '../../core/services/api-contracts';

@Component({ selector: 'app-orders', standalone: true, imports: [CommonModule, RouterLink], templateUrl: './orders.component.html', styleUrl: './orders.component.css' })
export class OrdersComponent implements OnInit {
  orders: OrderResponse[] = [];
  loading = true;
  errorMessage = '';
  constructor(private readonly ordersApi: OrdersApiService) {}
  ngOnInit(): void { this.loadOrders(); }
  loadOrders(): void {
    this.loading = true; this.errorMessage = '';
    this.ordersApi.getOrders().subscribe({
      next: (orders) => { this.orders = orders; this.loading = false; },
      error: (error: unknown) => { this.errorMessage = getApiErrorMessage(error); this.loading = false; }
    });
  }
}
