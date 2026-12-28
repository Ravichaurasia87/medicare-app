import { inject, Injectable, PLATFORM_ID } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { Observable, tap } from 'rxjs';
import { ApiService } from './api.service';
import { AuthResponse, AuthUser, LoginRequest, RegisterRequest } from './api-contracts';

@Injectable({ providedIn: 'root' })
export class AuthenticationService {
  private readonly api = inject(ApiService);
  private readonly platformId = inject(PLATFORM_ID);

  hasSession(): boolean {
    return isPlatformBrowser(this.platformId) && !!sessionStorage.getItem('medicare-token');
  }

  hasRole(...roles: AuthUser['role'][]): boolean {
    const role = this.currentRole();
    return role !== null && roles.includes(role);
  }

  private currentRole(): AuthUser['role'] | null {
    if (!this.hasSession()) return null;
    try {
      const token = sessionStorage.getItem('medicare-token');
      const payload = token?.split('.')[1];
      if (!payload) return null;
      const normalized = payload.replace(/-/g, '+').replace(/_/g, '/');
      const decoded = JSON.parse(atob(normalized.padEnd(Math.ceil(normalized.length / 4) * 4, '='))) as { role?: unknown };
      return decoded.role === 'ROLE_CUSTOMER' || decoded.role === 'ROLE_ADMIN' || decoded.role === 'ROLE_PHARMACIST'
        ? decoded.role
        : null;
    } catch {
      return null;
    }
  }

  register(request: RegisterRequest): Observable<AuthResponse> {
    return this.api.post<AuthResponse>('auth/register', request).pipe(tap((response) => this.storeToken(response)));
  }

  login(request: LoginRequest): Observable<AuthResponse> {
    return this.api.post<AuthResponse>('auth/login', request).pipe(tap((response) => this.storeToken(response)));
  }

  logout(): Observable<void> {
    return this.api.post<void>('auth/logout', {}).pipe(tap(() => {
      if (typeof sessionStorage !== 'undefined') sessionStorage.removeItem('medicare-token');
    }));
  }

  currentUser(): Observable<AuthUser> {
    return this.api.get<AuthUser>('auth/me');
  }

  private storeToken(response: AuthResponse): void {
    if (typeof sessionStorage !== 'undefined') sessionStorage.setItem('medicare-token', response.accessToken);
  }
}
