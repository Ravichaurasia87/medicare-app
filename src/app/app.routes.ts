import { Routes } from '@angular/router';
import { HomeComponent } from './modules/home/home.component';
import { AuthComponent } from './modules/auth/auth.component';
import { MedicineComponent } from './modules/medicine/medicine.component';
import { MedicineDetailComponent } from './modules/medicine/detail/medicine-detail.component';
import { CategoryComponent } from './modules/category/category.component';
import { CartComponent } from './modules/cart/cart.component';
import { CheckoutComponent } from './modules/checkout/checkout.component';
import { OrdersComponent } from './modules/orders/orders.component';
import { CustomerComponent } from './modules/customer/customer.component';
import { PharmacistComponent } from './modules/pharmacist/pharmacist.component';
import { AdminGuard, AuthGuard, PharmacistGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  { path: '', component: HomeComponent, title: 'MediCare | Healthcare made simple' },
  { path: 'auth', component: AuthComponent },
  { path: 'medicine/:id', component: MedicineDetailComponent, title: 'Medicine details | MediCare' },
  { path: 'medicine', component: MedicineComponent },
  { path: 'category', component: CategoryComponent },
  { path: 'cart', component: CartComponent, canActivate: [AuthGuard] },
  { path: 'checkout', component: CheckoutComponent, canActivate: [AuthGuard] },
  { path: 'orders', component: OrdersComponent, canActivate: [AuthGuard] },
  { path: 'customer', component: CustomerComponent, canActivate: [AuthGuard] },
  { path: 'admin', loadComponent: () => import('./modules/admin/admin.component').then((module) => module.AdminComponent), canActivate: [AdminGuard] },
  { path: 'pharmacist', component: PharmacistComponent, canActivate: [PharmacistGuard] },
  { path: '**', redirectTo: '' }
];
