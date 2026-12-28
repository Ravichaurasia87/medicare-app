import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthenticationService } from '../../core/services/authentication.service';
import { getApiErrorMessage } from '../../core/services/api-request-state';
import { PrescriptionApiService } from '../../core/services/prescription-api.service';
import { PrescriptionResponse } from '../../core/services/api-contracts';

@Component({ selector: 'app-customer', standalone: true, imports: [CommonModule, FormsModule, RouterLink], templateUrl: './customer.component.html', styleUrl: './customer.component.css' })
export class CustomerComponent implements OnInit {
  prescriptions: PrescriptionResponse[] = [];
  selectedFile: File | null = null;
  loading = false;
  uploading = false;
  errorMessage = '';
  successMessage = '';

  constructor(readonly auth: AuthenticationService, private readonly api: PrescriptionApiService) {}
  ngOnInit(): void { if (this.auth.hasSession()) this.loadPrescriptions(); }

  loadPrescriptions(): void {
    this.loading = true; this.errorMessage = '';
    this.api.getAll().subscribe({
      next: (items) => { this.prescriptions = items; this.loading = false; },
      error: (error: unknown) => { this.errorMessage = getApiErrorMessage(error); this.loading = false; }
    });
  }

  chooseFile(event: Event): void {
    const file = (event.target as HTMLInputElement).files?.[0] ?? null;
    this.errorMessage = '';
    this.selectedFile = file;
    if (file && file.size > 5 * 1024 * 1024) { this.selectedFile = null; this.errorMessage = 'Prescription files must be 5 MB or smaller.'; }
    else if (file && !['application/pdf', 'image/jpeg', 'image/png'].includes(file.type)) { this.selectedFile = null; this.errorMessage = 'Upload a PDF, JPG, or PNG file.'; }
  }

  upload(): void {
    if (!this.selectedFile) return;
    this.uploading = true; this.errorMessage = ''; this.successMessage = '';
    this.api.upload(this.selectedFile).subscribe({
      next: (item) => { this.prescriptions = [item, ...this.prescriptions]; this.selectedFile = null; this.uploading = false; this.successMessage = 'Prescription uploaded for review.'; },
      error: (error: unknown) => { this.errorMessage = getApiErrorMessage(error); this.uploading = false; }
    });
  }
}
