package com.medicare.controller;

import java.util.List;
import com.medicare.dto.ApiDtos.CategoryRequest;
import com.medicare.dto.ApiDtos.CategoryResponse;
import com.medicare.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService categories;
    public CategoryController(CategoryService categories) { this.categories = categories; }

    @GetMapping public List<CategoryResponse> getAll() { return categories.findAll(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasAuthority('ROLE_ADMIN')") public CategoryResponse create(@Valid @RequestBody CategoryRequest request) { return categories.create(request); }
    @PutMapping("/{id}") @PreAuthorize("hasAuthority('ROLE_ADMIN')") public CategoryResponse update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) { return categories.update(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasAuthority('ROLE_ADMIN')") public void delete(@PathVariable Long id) { categories.delete(id); }
}
