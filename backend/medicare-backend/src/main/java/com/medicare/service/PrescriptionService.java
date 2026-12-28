package com.medicare.service;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import com.medicare.dto.ApiDtos.PrescriptionResponse;
import com.medicare.dto.ApiDtos.PrescriptionFileResponse;
import com.medicare.dto.ApiDtos.PrescriptionReviewRequest;

public interface PrescriptionService {
    PrescriptionResponse upload(String email, MultipartFile file);
    PrescriptionResponse find(String email, String role, Long id);
    List<PrescriptionResponse> findForUser(String email);
    List<PrescriptionResponse> findAll();
    PrescriptionFileResponse download(String email, String role, Long id);
    PrescriptionResponse review(Long id, PrescriptionReviewRequest request);
}
