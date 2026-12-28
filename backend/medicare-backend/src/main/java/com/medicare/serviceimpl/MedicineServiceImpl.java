package com.medicare.serviceimpl;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import com.medicare.dto.ApiDtos.MedicineRequest;
import com.medicare.dto.ApiDtos.MedicineResponse;
import com.medicare.entity.Category;
import com.medicare.entity.Medicine;
import com.medicare.exception.ResourceNotFoundException;
import com.medicare.repository.CategoryRepository;
import com.medicare.repository.MedicineRepository;
import com.medicare.service.MedicineService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MedicineServiceImpl implements MedicineService {
    private final MedicineRepository medicines;
    private final CategoryRepository categories;
    public MedicineServiceImpl(MedicineRepository medicines, CategoryRepository categories) {
        this.medicines = medicines;
        this.categories = categories;
    }

    @Override @Transactional(readOnly = true)
    public List<MedicineResponse> findAll(String query, String category, BigDecimal minPrice, BigDecimal maxPrice, String sort) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        String categoryName = category == null ? "" : category.trim().toLowerCase(Locale.ROOT);
        var result = medicines.findAll().stream()
                .filter(Medicine::isAvailable)
                .filter(item -> q.isEmpty() || item.getName().toLowerCase(Locale.ROOT).contains(q) || item.getManufacturer().toLowerCase(Locale.ROOT).contains(q) || item.getBrand().toLowerCase(Locale.ROOT).contains(q))
                .filter(item -> categoryName.isEmpty() || item.getCategory().getSlug().equalsIgnoreCase(categoryName) || item.getCategory().getName().equalsIgnoreCase(categoryName))
                .filter(item -> minPrice == null || item.getPrice().compareTo(minPrice) >= 0)
                .filter(item -> maxPrice == null || item.getPrice().compareTo(maxPrice) <= 0);
        if ("price-low".equals(sort)) result = result.sorted(Comparator.comparing(Medicine::getPrice));
        else if ("price-high".equals(sort)) result = result.sorted(Comparator.comparing(Medicine::getPrice).reversed());
        else if ("discount".equals(sort)) result = result.sorted(Comparator.comparing(Medicine::getDiscountPercent).reversed());
        return result.map(MedicineResponse::from).toList();
    }

    @Override @Transactional(readOnly = true)
    public List<MedicineResponse> findAllForAdmin() {
        return medicines.findAll().stream().map(MedicineResponse::from).toList();
    }

    @Override @Transactional(readOnly = true)
    public MedicineResponse findById(Long id) {
        return medicines.findById(id).map(MedicineResponse::from).orElseThrow(() -> new ResourceNotFoundException("Medicine was not found."));
    }

    @Override @Transactional
    public MedicineResponse create(MedicineRequest request) {
        Medicine medicine = new Medicine();
        apply(medicine, request);
        return MedicineResponse.from(medicines.save(medicine));
    }

    @Override @Transactional
    public MedicineResponse update(Long id, MedicineRequest request) {
        Medicine medicine = medicines.findById(id).orElseThrow(() -> new ResourceNotFoundException("Medicine was not found."));
        apply(medicine, request);
        return MedicineResponse.from(medicines.save(medicine));
    }

    @Override @Transactional
    public void delete(Long id) {
        Medicine medicine = medicines.findById(id).orElseThrow(() -> new ResourceNotFoundException("Medicine was not found."));
        medicine.setAvailable(false);
        medicines.save(medicine);
    }

    private void apply(Medicine medicine, MedicineRequest request) {
        if (request.price().compareTo(request.mrp()) > 0) throw new IllegalArgumentException("Price cannot be greater than MRP.");
        Category category = categories.findById(request.categoryId()).orElseThrow(() -> new ResourceNotFoundException("Category was not found."));
        medicine.setName(request.name().trim()); medicine.setManufacturer(request.manufacturer().trim());
        medicine.setBrand(request.brand().trim()); medicine.setStrength(request.strength().trim());
        medicine.setPrice(request.price()); medicine.setMrp(request.mrp()); medicine.setDiscountPercent(request.discountPercent());
        medicine.setPrescriptionRequired(request.prescriptionRequired()); medicine.setAvailable(request.available());
        medicine.setImage(request.image()); medicine.setImageAlt(request.imageAlt()); medicine.setComposition(request.composition());
        medicine.setDescription(request.description()); medicine.setCategory(category);
        medicine.setGallery(request.gallery() == null || request.gallery().isEmpty() ? List.of(request.image()) : request.gallery());
    }
}
