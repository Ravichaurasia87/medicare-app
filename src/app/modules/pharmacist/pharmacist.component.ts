import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthenticationService } from '../../core/services/authentication.service';
import { getApiErrorMessage } from '../../core/services/api-request-state';
import { PrescriptionApiService } from '../../core/services/prescription-api.service';
import { AuthUser, PrescriptionResponse } from '../../core/services/api-contracts';

@Component({ selector: 'app-pharmacist', standalone: true, imports: [CommonModule, RouterLink], templateUrl: './pharmacist.component.html', styleUrl: './pharmacist.component.css' })
export class PharmacistComponent implements OnInit {
  prescriptions: PrescriptionResponse[] = [];
  user: AuthUser | null = null;
  loading = true;
  busyId: number | null = null;
  errorMessage = '';
  successMessage = '';

  constructor(readonly auth: AuthenticationService, private readonly api: PrescriptionApiService) {}
  ngOnInit(): void {
    if (!this.auth.hasSession()) { this.loading = false; return; }
    this.auth.currentUser().subscribe({
      next: (user) => { this.user = user; if (user.role === 'ROLE_PHARMACIST' || user.role === 'ROLE_ADMIN') this.loadPrescriptions(); else this.loading = false; },
      error: (error: unknown) => { this.errorMessage = getApiErrorMessage(error); this.loading = false; }
    });
  }

  loadPrescriptions(): void {
    this.loading = true; this.errorMessage = '';
    this.api.getAll().subscribe({
      next: (items) => { this.prescriptions = items; this.loading = false; },
      error: (error: unknown) => { this.errorMessage = getApiErrorMessage(error); this.loading = false; }
    });
  }

  review(item: PrescriptionResponse, status: 'APPROVED' | 'REJECTED'): void {
    this.busyId = item.id; this.errorMessage = ''; this.successMessage = '';
    this.api.review(item.id, status).subscribe({
      next: (updated) => { this.prescriptions = this.prescriptions.map((entry) => entry.id === updated.id ? updated : entry); this.busyId = null; this.successMessage = `Prescription ${status.toLowerCase()}.`; },
      error: (error: unknown) => { this.errorMessage = getApiErrorMessage(error); this.busyId = null; }
    });
  }

  openFile(item: PrescriptionResponse): void {
    this.api.downloadFile(item.id).subscribe({
      next: (blob) => { const url = URL.createObjectURL(blob); const link = document.createElement('a'); link.href = url; link.download = item.fileName; link.click(); URL.revokeObjectURL(url); },
      error: (error: unknown) => this.errorMessage = getApiErrorMessage(error)
    });
  }
}
