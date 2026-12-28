package com.medicare.controller;

import java.math.BigDecimal;
import java.util.List;
import com.medicare.dto.ApiDtos.MedicineRequest;
import com.medicare.dto.ApiDtos.MedicineResponse;
import com.medicare.service.MedicineService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {
    private final MedicineService medicines;
    public MedicineController(MedicineService medicines) { this.medicines = medicines; }

    @GetMapping
    public List<MedicineResponse> getAll(@RequestParam(required = false) String q,
                                         @RequestParam(required = false) String category,
                                         @RequestParam(required = false) BigDecimal minPrice,
                                         @RequestParam(required = false) BigDecimal maxPrice,
                                         @RequestParam(defaultValue = "relevance") String sort) {
        return medicines.findAll(q, category, minPrice, maxPrice, sort);
    }

    @GetMapping("/{id}") public MedicineResponse getById(@PathVariable Long id) { return medicines.findById(id); }
    @GetMapping("/manage") @PreAuthorize("hasAuthority('ROLE_ADMIN')") public List<MedicineResponse> getAllForAdmin() { return medicines.findAllForAdmin(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasAuthority('ROLE_ADMIN')") public MedicineResponse create(@Valid @RequestBody MedicineRequest request) { return medicines.create(request); }
    @PutMapping("/{id}") @PreAuthorize("hasAuthority('ROLE_ADMIN')") public MedicineResponse update(@PathVariable Long id, @Valid @RequestBody MedicineRequest request) { return medicines.update(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasAuthority('ROLE_ADMIN')") public void delete(@PathVariable Long id) { medicines.delete(id); }
}
