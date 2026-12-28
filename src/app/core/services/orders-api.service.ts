import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { CreateOrderRequest, OrderResponse } from './api-contracts';
import { ApiService } from './api.service';

@Injectable({ providedIn: 'root' })
export class OrdersApiService {
  private readonly api = inject(ApiService);
  placeOrder(request: CreateOrderRequest): Observable<OrderResponse> { return this.api.post<OrderResponse>('orders', request); }
  getOrders(): Observable<OrderResponse[]> { return this.api.get<OrderResponse[]>('orders'); }
  getStaffOrders(): Observable<OrderResponse[]> { return this.api.get<OrderResponse[]>('orders/staff'); }
  getById(id: number): Observable<OrderResponse> { return this.api.get<OrderResponse>(`orders/${id}`); }
  cancel(id: number): Observable<OrderResponse> { return this.api.patch<OrderResponse>(`orders/${id}/cancel`, {}); }
  updateStatus(id: number, status: OrderResponse['status']): Observable<OrderResponse> { return this.api.patch<OrderResponse>(`orders/${id}/status`, { status }); }
}
