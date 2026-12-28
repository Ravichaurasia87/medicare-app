import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CartApiService } from '../../core/services/cart-api.service';
import { CategoryApiService } from '../../core/services/category-api.service';
import { getApiErrorMessage } from '../../core/services/api-request-state';
import { CategoryDto } from '../../core/services/api-contracts';
import { MedicineApiService } from '../../core/services/medicine-api.service';
import { Medicine } from '../../shared/medicine-card/medicine.model';
import { ProductCardComponent } from '../../shared/product-card/product-card.component';

@Component({ selector: 'app-home', standalone: true, imports: [CommonModule, RouterLink, ProductCardComponent], templateUrl: './home.component.html', styleUrl: './home.component.css' })
export class HomeComponent implements OnInit {
  medicines: Medicine[] = [];
  categories: CategoryDto[] = [];
  medicineLoading = true;
  categoryLoading = true;
  medicineError = '';
  categoryError = '';
  cartError = '';
  cartMessage = '';

  constructor(private readonly medicineApi: MedicineApiService, private readonly categoryApi: CategoryApiService, private readonly cart: CartApiService) {}
  ngOnInit(): void { this.reloadMedicines(); this.reloadCategories(); }
  reloadMedicines(): void {
    this.medicineLoading = true; this.medicineError = '';
    this.medicineApi.getAll().subscribe({
      next: (items) => { this.medicines = items; this.medicineLoading = false; },
      error: (error: unknown) => { this.medicineError = getApiErrorMessage(error); this.medicineLoading = false; }
    });
  }
  reloadCategories(): void {
    this.categoryLoading = true; this.categoryError = '';
    this.categoryApi.getAll().subscribe({
      next: (items) => { this.categories = items; this.categoryLoading = false; },
      error: (error: unknown) => { this.categoryError = getApiErrorMessage(error); this.categoryLoading = false; }
    });
  }
  get popularProducts(): Medicine[] { return this.medicines.slice(0, 4); }
  get featuredProducts(): Medicine[] { return this.medicines.slice(4, 7); }
  categoryTone(index: number): string { return ['rose', 'sage', 'peach', 'blue', 'lavender'][index % 5]; }
  addToCart(medicineId: number): void {
    if (!medicineId) return;
    this.cart.addItem(medicineId, 1).subscribe({
      next: () => { this.cartMessage = 'Added to your cart.'; this.cartError = ''; },
      error: (error: unknown) => { this.cartError = getApiErrorMessage(error); this.cartMessage = ''; }
    });
  }
}
