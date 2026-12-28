export interface Medicine {
  id: number;
  name: string;
  strength: string;
  manufacturer: string;
  category: string;
  price: number;
  mrp: number;
  discountPercent: number;
  prescriptionRequired: boolean;
  image: string;
  imageAlt: string;
  brand?: string;
  composition?: string;
  description?: string;
  available?: boolean;
  gallery?: string[];
}

export interface CartLine {
  medicine: Medicine;
  quantity: number;
}
