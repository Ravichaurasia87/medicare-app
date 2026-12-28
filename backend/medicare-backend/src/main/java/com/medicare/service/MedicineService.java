package com.medicare.service;

import java.math.BigDecimal;
import java.util.List;
import com.medicare.dto.ApiDtos.MedicineRequest;
import com.medicare.dto.ApiDtos.MedicineResponse;

public interface MedicineService {
    List<MedicineResponse> findAll(String query, String category, BigDecimal minPrice, BigDecimal maxPrice, String sort);
    List<MedicineResponse> findAllForAdmin();
    MedicineResponse findById(Long id);
    MedicineResponse create(MedicineRequest request);
    MedicineResponse update(Long id, MedicineRequest request);
    void delete(Long id);
}
