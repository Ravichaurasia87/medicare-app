import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { PrescriptionResponse } from './api-contracts';

@Injectable({ providedIn: 'root' })
export class PrescriptionApiService {
  private readonly api = inject(ApiService);

  upload(file: File): Observable<PrescriptionResponse> {
    const body = new FormData();
    body.append('file', file, file.name);
    return this.api.post<PrescriptionResponse>('prescriptions', body);
  }

  getAll(): Observable<PrescriptionResponse[]> { return this.api.get<PrescriptionResponse[]>('prescriptions'); }
  getById(id: number): Observable<PrescriptionResponse> { return this.api.get<PrescriptionResponse>(`prescriptions/${id}`); }
  downloadFile(id: number): Observable<Blob> { return this.api.download(`prescriptions/${id}/file`); }
  review(id: number, status: 'APPROVED' | 'REJECTED', reviewNote = ''): Observable<PrescriptionResponse> {
    return this.api.patch<PrescriptionResponse>(`prescriptions/${id}/review`, { status, reviewNote });
  }
}
