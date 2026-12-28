package com.medicare.serviceimpl;

import java.util.List;
import java.util.Locale;

import com.medicare.dto.ApiDtos.CategoryRequest;
import com.medicare.dto.ApiDtos.CategoryResponse;
import com.medicare.entity.Category;
import com.medicare.exception.ConflictException;
import com.medicare.exception.ResourceNotFoundException;
import com.medicare.repository.CategoryRepository;
import com.medicare.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categories;
    public CategoryServiceImpl(CategoryRepository categories) { this.categories = categories; }

    @Override @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() { return categories.findAll().stream().map(CategoryResponse::from).toList(); }

    @Override @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (categories.findBySlug(request.slug()).isPresent()) throw new ConflictException("A category with this slug already exists.");
        Category category = new Category();
        apply(category, request);
        return CategoryResponse.from(categories.save(category));
    }

    @Override @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = categories.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category was not found."));
        categories.findBySlug(request.slug()).filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> { throw new ConflictException("A category with this slug already exists."); });
        apply(category, request);
        return CategoryResponse.from(categories.save(category));
    }

    @Override @Transactional
    public void delete(Long id) {
        Category category = categories.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category was not found."));
        categories.delete(category);
    }

    private void apply(Category category, CategoryRequest request) {
        category.setName(request.name().trim());
        category.setSlug(request.slug().trim().toLowerCase(Locale.ROOT));
        category.setDescription(request.description());
        category.setImage(request.image());
    }
}
