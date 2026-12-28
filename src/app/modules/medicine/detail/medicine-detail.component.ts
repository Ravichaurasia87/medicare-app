import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { CartApiService } from '../../../core/services/cart-api.service';
import { getApiErrorMessage } from '../../../core/services/api-request-state';
import { MedicineApiService } from '../../../core/services/medicine-api.service';
import { Medicine } from '../../../shared/medicine-card/medicine.model';

@Component({
  selector: 'app-medicine-detail',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './medicine-detail.component.html',
  styleUrl: './medicine-detail.component.css'
})
export class MedicineDetailComponent implements OnInit {
  medicine?: Medicine;
  selectedImage = '';
  quantity = 1;
  added = false;
  loading = true;
  errorMessage = '';

  constructor(private readonly route: ActivatedRoute, private readonly medicineApi: MedicineApiService, private readonly cart: CartApiService) {}

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.medicineApi.getById(id).subscribe({
      next: (medicine) => { this.medicine = medicine; this.selectedImage = medicine.image; this.loading = false; },
      error: (error: unknown) => { this.errorMessage = getApiErrorMessage(error); this.loading = false; }
    });
  }

  get galleryImages(): string[] {
    if (!this.medicine) return [];
    return this.medicine.gallery?.length ? this.medicine.gallery : [this.medicine.image];
  }

  changeQuantity(delta: number): void {
    this.quantity = Math.min(10, Math.max(1, this.quantity + delta));
  }

  normalizeQuantity(value: number | string): void {
    const parsed = Number(value);
    this.quantity = Number.isFinite(parsed) ? Math.min(10, Math.max(1, Math.trunc(parsed))) : 1;
  }

  addToCart(): void {
    if (!this.medicine) return;
    this.cart.addItem(this.medicine.id, this.quantity).subscribe({
      next: () => { this.added = true; this.errorMessage = ''; },
      error: (error: unknown) => { this.errorMessage = getApiErrorMessage(error); this.added = false; }
    });
  }
}
