package com.medicare.service;

import java.util.List;
import com.medicare.dto.ApiDtos.CategoryRequest;
import com.medicare.dto.ApiDtos.CategoryResponse;

public interface CategoryService {
    List<CategoryResponse> findAll();
    CategoryResponse create(CategoryRequest request);
    CategoryResponse update(Long id, CategoryRequest request);
    void delete(Long id);
}
