import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CategoryApiService } from '../../core/services/category-api.service';
import { getApiErrorMessage } from '../../core/services/api-request-state';
import { CategoryDto } from '../../core/services/api-contracts';

@Component({ selector: 'app-category', standalone: true, imports: [CommonModule, RouterLink], templateUrl: './category.component.html', styleUrl: './category.component.css' })
export class CategoryComponent implements OnInit {
  categories: CategoryDto[] = [];
  loading = true;
  errorMessage = '';

  constructor(private readonly categoryApi: CategoryApiService) {}

  ngOnInit(): void { this.loadCategories(); }
  loadCategories(): void {
    this.loading = true; this.errorMessage = '';
    this.categoryApi.getAll().subscribe({
      next: (categories) => { this.categories = categories; this.loading = false; },
      error: (error: unknown) => { this.errorMessage = getApiErrorMessage(error); this.loading = false; }
    });
  }
}
