package com.medicare.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.medicare.entity.Medicine;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    List<Medicine> findByNameContainingIgnoreCaseOrManufacturerContainingIgnoreCase(String name, String manufacturer);
}
