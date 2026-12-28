import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { AuthenticationService } from '../../core/services/authentication.service';
import { CartApiService } from '../../core/services/cart-api.service';

@Component({ selector: 'app-header', standalone: true, imports: [CommonModule, RouterLink], templateUrl: './header.component.html', styleUrl: './header.component.css' })
export class HeaderComponent implements OnInit {
  readonly cart = inject(CartApiService);
  readonly auth = inject(AuthenticationService);
  ngOnInit(): void {
    if (this.auth.hasSession()) this.cart.getCart().subscribe({ error: () => this.cart.snapshot.set(null) });
  }
}
