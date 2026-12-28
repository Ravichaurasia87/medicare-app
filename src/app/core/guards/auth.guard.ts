import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthenticationService } from '../services/authentication.service';

export const AuthGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthenticationService);
  const router = inject(Router);
  return auth.hasSession() || router.createUrlTree(['/auth'], { queryParams: { returnUrl: state.url } });
};

export const AdminGuard: CanActivateFn = () => {
  const auth = inject(AuthenticationService);
  const router = inject(Router);
  if (!auth.hasSession()) return router.createUrlTree(['/auth']);
  return auth.hasRole('ROLE_ADMIN') || router.createUrlTree(['/']);
};

export const PharmacistGuard: CanActivateFn = () => {
  const auth = inject(AuthenticationService);
  const router = inject(Router);
  if (!auth.hasSession()) return router.createUrlTree(['/auth']);
  return auth.hasRole('ROLE_PHARMACIST', 'ROLE_ADMIN') || router.createUrlTree(['/']);
};
