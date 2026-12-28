package com.medicare.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.medicare.entity.Prescription;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    boolean existsByUser_IdAndStatus(Long userId, String status);
    Optional<Prescription> findByIdAndUserId(Long id, Long userId);
    List<Prescription> findAllByUserIdOrderByUploadedAtDesc(Long userId);
}
