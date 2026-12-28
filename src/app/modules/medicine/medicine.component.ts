import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { CartApiService } from '../../core/services/cart-api.service';
import { CategoryApiService } from '../../core/services/category-api.service';
import { getApiErrorMessage } from '../../core/services/api-request-state';
import { MedicineApiService } from '../../core/services/medicine-api.service';
import { MedicineCardComponent } from '../../shared/medicine-card/medicine-card.component';
import { Medicine } from '../../shared/medicine-card/medicine.model';

@Component({ selector: 'app-medicine', standalone: true, imports: [CommonModule, FormsModule, RouterLink, MedicineCardComponent], templateUrl: './medicine.component.html', styleUrl: './medicine.component.css' })
export class MedicineComponent implements OnInit {
  searchTerm = '';
  categoryFilter = 'All categories';
  priceFilter = 'Any price';
  sortBy: 'relevance' | 'price-low' | 'price-high' | 'discount' = 'relevance';
  medicines: Medicine[] = [];
  loading = true;
  errorMessage = '';
  addedMedicine = '';
  addingMedicine = false;
  private toastTimer?: ReturnType<typeof setTimeout>;
  categories: string[] = ['All categories'];

  constructor(private readonly medicineApi: MedicineApiService, private readonly categoryApi: CategoryApiService, private readonly cart: CartApiService, private readonly route: ActivatedRoute) {}
  ngOnInit(): void {
    const category = this.route.snapshot.queryParamMap.get('category');
    if (category) this.categoryFilter = category;
    this.categoryApi.getAll().subscribe({
      next: (items) => { this.categories = ['All categories', ...items.map((item) => item.name)]; },
      error: (error: unknown) => { this.errorMessage = getApiErrorMessage(error); }
    });
    this.loadMedicines();
  }
  get cartCount(): number { return this.cart.itemCount(); }
  get filteredMedicines(): Medicine[] { return this.medicines; }

  loadMedicines(): void {
    this.loading = true;
    this.errorMessage = '';
    const prices: Record<string, { minPrice?: number; maxPrice?: number }> = {
      'Under ₹100': { maxPrice: 99 }, '₹100–₹300': { minPrice: 100, maxPrice: 300 }, 'Over ₹300': { minPrice: 301 }
    };
    this.medicineApi.getAll({
      q: this.searchTerm.trim() || undefined,
      category: this.categoryFilter === 'All categories' ? undefined : this.categoryFilter,
      ...prices[this.priceFilter],
      sort: this.sortBy
    }).subscribe({
      next: (medicines) => { this.medicines = medicines; this.loading = false; },
      error: (error: unknown) => { this.errorMessage = getApiErrorMessage(error); this.loading = false; }
    });
  }

  clearFilters(): void {
    this.searchTerm = ''; this.categoryFilter = 'All categories'; this.priceFilter = 'Any price'; this.sortBy = 'relevance';
    this.loadMedicines();
  }

  addToCart(medicine: Medicine): void {
    this.addingMedicine = true;
    this.cart.addItem(medicine.id, 1).subscribe({
      next: () => {
        this.addedMedicine = medicine.name; this.addingMedicine = false;
        if (this.toastTimer) clearTimeout(this.toastTimer);
        this.toastTimer = setTimeout(() => this.addedMedicine = '', 2600);
      },
      error: (error: unknown) => { this.errorMessage = getApiErrorMessage(error); this.addingMedicine = false; }
    });
  }
}
