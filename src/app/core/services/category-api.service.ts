import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { CategoryDto, CategoryWriteRequest } from './api-contracts';
import { ApiService } from './api.service';

@Injectable({ providedIn: 'root' })
export class CategoryApiService {
  private readonly api = inject(ApiService);
  getAll(): Observable<CategoryDto[]> { return this.api.get<CategoryDto[]>('categories'); }
  create(request: CategoryWriteRequest): Observable<CategoryDto> { return this.api.post<CategoryDto>('categories', request); }
  update(id: number, request: CategoryWriteRequest): Observable<CategoryDto> { return this.api.put<CategoryDto>(`categories/${id}`, request); }
  delete(id: number): Observable<void> { return this.api.delete<void>(`categories/${id}`); }
}
