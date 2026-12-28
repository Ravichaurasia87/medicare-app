import { HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { MedicineResponse, MedicineSearchParams, MedicineWriteRequest } from './api-contracts';
import { ApiService } from './api.service';

@Injectable({ providedIn: 'root' })
export class MedicineApiService {
  private readonly api = inject(ApiService);

  getAll(filters: MedicineSearchParams = {}): Observable<MedicineResponse[]> {
    let params = new HttpParams();
    Object.entries(filters).forEach(([key, value]) => {
      if (value !== undefined && value !== '') params = params.set(key, String(value));
    });
    return this.api.get<MedicineResponse[]>('medicines', params);
  }

  getAllForAdmin(): Observable<MedicineResponse[]> { return this.api.get<MedicineResponse[]>('medicines/manage'); }

  getById(id: number): Observable<MedicineResponse> {
    return this.api.get<MedicineResponse>(`medicines/${id}`);
  }

  create(request: MedicineWriteRequest): Observable<MedicineResponse> { return this.api.post<MedicineResponse>('medicines', request); }
  update(id: number, request: MedicineWriteRequest): Observable<MedicineResponse> { return this.api.put<MedicineResponse>(`medicines/${id}`, request); }
  delete(id: number): Observable<void> { return this.api.delete<void>(`medicines/${id}`); }
}
