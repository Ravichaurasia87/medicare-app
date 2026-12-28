import { CartLine, Medicine } from '../../shared/medicine-card/medicine.model';

export interface AuthUser {
  id: string;
  fullName: string;
  email: string;
  role: 'ROLE_CUSTOMER' | 'ROLE_PHARMACIST' | 'ROLE_ADMIN';
}

export interface LoginRequest { email: string; password: string; }
export interface RegisterRequest { fullName: string; email: string; password: string; }
export interface AuthResponse { accessToken: string; tokenType: 'Bearer'; user: AuthUser; }

export interface CategoryDto {
  id: number;
  name: string;
  slug: string;
  description: string;
  image: string;
}

export interface CategoryWriteRequest { name: string; slug: string; description: string; image: string; }
export interface MedicineWriteRequest {
  name: string;
  manufacturer: string;
  brand: string;
  strength: string;
  price: number;
  mrp: number;
  discountPercent: number;
  prescriptionRequired: boolean;
  available: boolean;
  image: string;
  imageAlt: string;
  composition: string;
  description: string;
  categoryId: number;
  gallery: string[];
}

export interface MedicineSearchParams {
  q?: string;
  category?: string;
  minPrice?: number;
  maxPrice?: number;
  sort?: 'relevance' | 'price-low' | 'price-high' | 'discount';
}

export interface CartResponse {
  items: CartLine[];
  itemCount: number;
  subtotal: number;
  discountTotal: number;
  amountDue: number;
}

export interface DeliveryAddressRequest {
  label: string;
  recipient: string;
  phone: string;
  line: string;
  city: string;
  postalCode: string;
}

export interface CreateOrderRequest {
  address: DeliveryAddressRequest;
  paymentMethod: 'cod';
}

export interface OrderResponse {
  id: number;
  orderNumber: string;
  status: 'PLACED' | 'PROCESSING' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED';
  createdAt: string;
  address: DeliveryAddressRequest;
  paymentMethod: string;
  items: CartLine[];
  subtotal: number;
  discountTotal: number;
  amountDue: number;
}

export interface PrescriptionResponse {
  id: number;
  fileName: string;
  status: 'PENDING' | 'APPROVED' | 'REJECTED';
  reviewNote?: string;
  uploadedAt: string;
}

export type MedicineResponse = Medicine;
