import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Medicine } from '../medicine-card/medicine.model';

@Component({ selector: 'app-product-card', standalone: true, imports: [CommonModule, RouterLink], templateUrl: './product-card.component.html', styleUrl: './product-card.component.css' })
export class ProductCardComponent {
  @Input({ required: true }) medicine!: Medicine;
  @Output() addToCart = new EventEmitter<number>();
}
