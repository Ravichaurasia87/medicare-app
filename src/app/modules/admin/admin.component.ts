import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CategoryApiService } from '../../core/services/category-api.service';
import { CategoryDto, CategoryWriteRequest, MedicineWriteRequest, OrderResponse } from '../../core/services/api-contracts';
import { getApiErrorMessage } from '../../core/services/api-request-state';
import { MedicineApiService } from '../../core/services/medicine-api.service';
import { OrdersApiService } from '../../core/services/orders-api.service';
import { MedicineResponse } from '../../core/services/api-contracts';

type AdminSection = 'overview' | 'medicines' | 'categories' | 'orders';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin.component.html',
  styleUrl: './admin.component.css'
})
export class AdminComponent implements OnInit {
  section: AdminSection = 'overview';
  medicines: MedicineResponse[] = [];
  categories: CategoryDto[] = [];
  orders: OrderResponse[] = [];
  medicineLoading = true;
  categoryLoading = true;
  orderLoading = true;
  medicineError = '';
  categoryError = '';
  orderError = '';
  actionError = '';
  successMessage = '';
  saving = false;
  busyOrderId: number | null = null;
  medicineSearch = '';
  categorySearch = '';
  editingMedicineId: number | null = null;
  editingCategoryId: number | null = null;

  medicineForm: MedicineWriteRequest = this.emptyMedicine();
  categoryForm: CategoryWriteRequest = this.emptyCategory();

  constructor(
    private readonly medicineApi: MedicineApiService,
    private readonly categoryApi: CategoryApiService,
    private readonly ordersApi: OrdersApiService
  ) {}

  ngOnInit(): void {
    this.loadMedicines();
    this.loadCategories();
    this.loadOrders();
  }

  get visibleMedicines(): MedicineResponse[] {
    const query = this.medicineSearch.trim().toLowerCase();
    return this.medicines.filter((medicine) => !query || `${medicine.name} ${medicine.manufacturer} ${medicine.brand}`.toLowerCase().includes(query));
  }

  get visibleCategories(): CategoryDto[] {
    const query = this.categorySearch.trim().toLowerCase();
    return this.categories.filter((category) => !query || `${category.name} ${category.slug}`.toLowerCase().includes(query));
  }

  get activeMedicineCount(): number { return this.medicines.filter((medicine) => medicine.available).length; }
  get openOrderCount(): number { return this.orders.filter((order) => !['DELIVERED', 'CANCELLED'].includes(order.status)).length; }

  allowedOrderStatuses(order: OrderResponse): OrderResponse['status'][] {
    switch (order.status) {
      case 'PLACED': return ['PROCESSING', 'CANCELLED'];
      case 'PROCESSING': return ['SHIPPED', 'CANCELLED'];
      case 'SHIPPED': return ['DELIVERED'];
      default: return [];
    }
  }

  setSection(section: AdminSection): void {
    this.section = section;
    this.clearMessages();
  }

  addMedicine(): void {
    this.cancelMedicineEdit();
    this.setSection('medicines');
  }

  addCategory(): void {
    this.cancelCategoryEdit();
    this.setSection('categories');
  }

  loadMedicines(): void {
    this.medicineLoading = true;
    this.medicineError = '';
    this.medicineApi.getAllForAdmin().subscribe({
      next: (items) => { this.medicines = items; this.medicineLoading = false; },
      error: (error: unknown) => { this.medicineError = getApiErrorMessage(error); this.medicineLoading = false; }
    });
  }

  loadCategories(): void {
    this.categoryLoading = true;
    this.categoryError = '';
    this.categoryApi.getAll().subscribe({
      next: (items) => { this.categories = items; this.categoryLoading = false; },
      error: (error: unknown) => { this.categoryError = getApiErrorMessage(error); this.categoryLoading = false; }
    });
  }

  loadOrders(): void {
    this.orderLoading = true;
    this.orderError = '';
    this.ordersApi.getStaffOrders().subscribe({
      next: (items) => { this.orders = items; this.orderLoading = false; },
      error: (error: unknown) => { this.orderError = getApiErrorMessage(error); this.orderLoading = false; }
    });
  }

  editMedicine(medicine: MedicineResponse): void {
    const category = this.categories.find((item) => item.name === medicine.category);
    if (!category) {
      this.actionError = 'The medicine category is missing. Reload categories before editing this medicine.';
      return;
    }
    this.clearMessages();
    this.editingMedicineId = medicine.id;
    this.medicineForm = {
      name: medicine.name,
      manufacturer: medicine.manufacturer,
      brand: medicine.brand ?? medicine.manufacturer,
      strength: medicine.strength,
      price: medicine.price,
      mrp: medicine.mrp,
      discountPercent: medicine.discountPercent,
      prescriptionRequired: medicine.prescriptionRequired,
      available: medicine.available ?? true,
      image: medicine.image,
      imageAlt: medicine.imageAlt,
      composition: medicine.composition ?? '',
      description: medicine.description ?? '',
      categoryId: category.id,
      gallery: medicine.gallery ?? [medicine.image]
    };
    this.section = 'medicines';
  }

  saveMedicine(): void {
    this.clearMessages();
    if (!this.medicineForm.categoryId) {
      this.actionError = 'Choose a category for this medicine.';
      return;
    }
    this.saving = true;
    const request = { ...this.medicineForm, gallery: this.medicineForm.gallery?.filter(Boolean) ?? [] };
    const save = this.editingMedicineId === null
      ? this.medicineApi.create(request)
      : this.medicineApi.update(this.editingMedicineId, request);
    save.subscribe({
      next: () => {
        this.saving = false;
        this.successMessage = this.editingMedicineId === null ? 'Medicine added to the catalog.' : 'Medicine details updated.';
        this.cancelMedicineEdit();
        this.loadMedicines();
      },
      error: (error: unknown) => { this.actionError = getApiErrorMessage(error); this.saving = false; }
    });
  }

  toggleMedicineAvailability(medicine: MedicineResponse): void {
    const category = this.categories.find((item) => item.name === medicine.category);
    if (!category) { this.actionError = 'Unable to find the medicine category.'; return; }
    this.clearMessages();
    this.saving = true;
    const request: MedicineWriteRequest = {
      name: medicine.name, manufacturer: medicine.manufacturer, brand: medicine.brand ?? medicine.manufacturer,
      strength: medicine.strength, price: medicine.price, mrp: medicine.mrp, discountPercent: medicine.discountPercent,
      prescriptionRequired: medicine.prescriptionRequired, available: !(medicine.available ?? true), image: medicine.image,
      imageAlt: medicine.imageAlt, composition: medicine.composition ?? '', description: medicine.description ?? '',
      categoryId: category.id, gallery: medicine.gallery ?? [medicine.image]
    };
    this.medicineApi.update(medicine.id, request).subscribe({
      next: (updated) => {
        this.medicines = this.medicines.map((item) => item.id === updated.id ? updated : item);
        this.successMessage = updated.available ? 'Medicine is now available.' : 'Medicine is now unavailable.';
        this.saving = false;
      },
      error: (error: unknown) => { this.actionError = getApiErrorMessage(error); this.saving = false; }
    });
  }

  deactivateMedicine(medicine: MedicineResponse): void {
    if (!confirm(`Make ${medicine.name} unavailable?`)) return;
    this.clearMessages();
    this.saving = true;
    this.medicineApi.delete(medicine.id).subscribe({
      next: () => {
        this.medicines = this.medicines.map((item) => item.id === medicine.id ? { ...item, available: false } : item);
        this.successMessage = 'Medicine is now unavailable in the customer catalog.';
        this.saving = false;
      },
      error: (error: unknown) => { this.actionError = getApiErrorMessage(error); this.saving = false; }
    });
  }

  cancelMedicineEdit(): void {
    this.editingMedicineId = null;
    this.medicineForm = this.emptyMedicine();
  }

  editCategory(category: CategoryDto): void {
    this.clearMessages();
    this.editingCategoryId = category.id;
    this.categoryForm = { name: category.name, slug: category.slug, description: category.description, image: category.image };
    this.section = 'categories';
  }

  saveCategory(): void {
    this.clearMessages();
    this.saving = true;
    const save = this.editingCategoryId === null
      ? this.categoryApi.create(this.categoryForm)
      : this.categoryApi.update(this.editingCategoryId, this.categoryForm);
    save.subscribe({
      next: () => {
        this.successMessage = this.editingCategoryId === null ? 'Category created.' : 'Category updated.';
        this.cancelCategoryEdit();
        this.saving = false;
        this.loadCategories();
      },
      error: (error: unknown) => { this.actionError = getApiErrorMessage(error); this.saving = false; }
    });
  }

  deleteCategory(category: CategoryDto): void {
    if (!confirm(`Delete the ${category.name} category?`)) return;
    this.clearMessages();
    this.saving = true;
    this.categoryApi.delete(category.id).subscribe({
      next: () => {
        this.categories = this.categories.filter((item) => item.id !== category.id);
        this.successMessage = 'Category deleted.';
        this.saving = false;
      },
      error: (error: unknown) => { this.actionError = getApiErrorMessage(error); this.saving = false; }
    });
  }

  cancelCategoryEdit(): void {
    this.editingCategoryId = null;
    this.categoryForm = this.emptyCategory();
  }

  updateOrderStatus(order: OrderResponse, status: OrderResponse['status']): void {
    if (status === order.status) return;
    this.clearMessages();
    this.busyOrderId = order.id;
    this.ordersApi.updateStatus(order.id, status).subscribe({
      next: (updated) => {
        this.orders = this.orders.map((item) => item.id === updated.id ? updated : item);
        this.successMessage = `Order ${updated.orderNumber} updated to ${updated.status.toLowerCase()}.`;
        this.busyOrderId = null;
      },
      error: (error: unknown) => { this.actionError = getApiErrorMessage(error); this.busyOrderId = null; }
    });
  }

  private clearMessages(): void { this.actionError = ''; this.successMessage = ''; }

  private emptyMedicine(): MedicineWriteRequest {
    return {
      name: '', manufacturer: '', brand: '', strength: '', price: 0, mrp: 0, discountPercent: 0,
      prescriptionRequired: false, available: true, image: '', imageAlt: '', composition: '',
      description: '', categoryId: 0, gallery: []
    };
  }

  private emptyCategory(): CategoryWriteRequest { return { name: '', slug: '', description: '', image: '' }; }
}
