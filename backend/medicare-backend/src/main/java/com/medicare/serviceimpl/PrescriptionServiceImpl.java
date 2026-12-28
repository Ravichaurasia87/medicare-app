package com.medicare.serviceimpl;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

import com.medicare.dto.ApiDtos.PrescriptionResponse;
import com.medicare.dto.ApiDtos.PrescriptionFileResponse;
import com.medicare.dto.ApiDtos.PrescriptionReviewRequest;
import com.medicare.entity.AppUser;
import com.medicare.entity.AppRole;
import com.medicare.entity.Prescription;
import com.medicare.exception.ResourceNotFoundException;
import com.medicare.repository.PrescriptionRepository;
import com.medicare.repository.UserRepository;
import com.medicare.service.PrescriptionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PrescriptionServiceImpl implements PrescriptionService {
    private final PrescriptionRepository prescriptions;
    private final UserRepository users;
    public PrescriptionServiceImpl(PrescriptionRepository prescriptions, UserRepository users) {
        this.prescriptions = prescriptions; this.users = users;
    }

    @Override @Transactional
    public PrescriptionResponse upload(String email, MultipartFile file) {
        if (file.isEmpty()) throw new IllegalArgumentException("Choose a prescription file to upload.");
        if (file.getSize() > 5 * 1024 * 1024) throw new IllegalArgumentException("Prescription files must be 5 MB or smaller.");
        try {
            byte[] contents = file.getBytes();
            String fileName = safeFileName(file.getOriginalFilename());
            String extension = extension(fileName);
            String detectedType = detectContentType(contents);
            String declaredType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
            String expectedType = switch (extension) {
                case "pdf" -> "application/pdf";
                case "jpg", "jpeg" -> "image/jpeg";
                case "png" -> "image/png";
                default -> throw new IllegalArgumentException("Upload a PDF, JPG, or PNG file.");
            };
            if (!expectedType.equals(detectedType) || !expectedType.equals(declaredType)) {
                throw new IllegalArgumentException("The file extension, MIME type, and file contents must match (PDF, JPG, or PNG).");
            }
            Prescription prescription = new Prescription();
            prescription.setUser(user(email)); prescription.setFileName(fileName);
            prescription.setContentType(detectedType); prescription.setContents(contents);
            prescription.setStatus("PENDING"); prescription.setUploadedAt(Instant.now());
            return response(prescriptions.save(prescription));
        } catch (IOException exception) {
            throw new IllegalArgumentException("The prescription file could not be read.");
        }
    }

    private String safeFileName(String originalName) {
        if (originalName == null || originalName.isBlank()) throw new IllegalArgumentException("The uploaded file must have a name.");
        String normalized = originalName.replace('\\', '/');
        String fileName = normalized.substring(normalized.lastIndexOf('/') + 1).trim();
        if (fileName.isBlank() || fileName.length() > 255 || fileName.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("The uploaded file name is invalid.");
        }
        return fileName;
    }

    private String extension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot < 0 ? "" : fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private String detectContentType(byte[] contents) {
        if (contents.length >= 5 && contents[0] == '%' && contents[1] == 'P' && contents[2] == 'D' && contents[3] == 'F' && contents[4] == '-') {
            return "application/pdf";
        }
        if (contents.length >= 3 && (contents[0] & 0xff) == 0xff && (contents[1] & 0xff) == 0xd8 && (contents[2] & 0xff) == 0xff) {
            return "image/jpeg";
        }
        byte[] pngSignature = {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a};
        if (contents.length >= pngSignature.length) {
            boolean matches = true;
            for (int i = 0; i < pngSignature.length; i++) matches &= contents[i] == pngSignature[i];
            if (matches) return "image/png";
        }
        throw new IllegalArgumentException("The uploaded file contents are not a supported PDF, JPG, or PNG.");
    }

    @Override @Transactional(readOnly = true)
    public PrescriptionResponse find(String email, String role, Long id) {
        Prescription prescription = AppRole.CUSTOMER.equals(role)
                ? prescriptions.findByIdAndUserId(id, user(email).getId()).orElseThrow(() -> new ResourceNotFoundException("Prescription was not found."))
                : prescriptions.findById(id).orElseThrow(() -> new ResourceNotFoundException("Prescription was not found."));
        return response(prescription);
    }

    @Override @Transactional(readOnly = true)
    public List<PrescriptionResponse> findForUser(String email) {
        return prescriptions.findAllByUserIdOrderByUploadedAtDesc(user(email).getId()).stream().map(this::response).toList();
    }

    @Override @Transactional(readOnly = true)
    public List<PrescriptionResponse> findAll() {
        return prescriptions.findAll().stream().map(this::response).toList();
    }

    @Override @Transactional(readOnly = true)
    public PrescriptionFileResponse download(String email, String role, Long id) {
        Prescription prescription = fileForUser(email, role, id);
        return new PrescriptionFileResponse(prescription.getFileName(), prescription.getContentType(), prescription.getContents());
    }

    @Override @Transactional
    public PrescriptionResponse review(Long id, PrescriptionReviewRequest request) {
        if (!List.of("APPROVED", "REJECTED").contains(request.status())) throw new IllegalArgumentException("Review status must be APPROVED or REJECTED.");
        Prescription prescription = prescriptions.findById(id).orElseThrow(() -> new ResourceNotFoundException("Prescription was not found."));
        if (!"PENDING".equals(prescription.getStatus())) throw new IllegalArgumentException("This prescription has already been reviewed.");
        prescription.setStatus(request.status()); prescription.setReviewNote(request.reviewNote());
        return response(prescriptions.save(prescription));
    }

    @Transactional(readOnly = true)
    public Prescription fileForUser(String email, String role, Long id) {
        return AppRole.CUSTOMER.equals(role)
                ? prescriptions.findByIdAndUserId(id, user(email).getId()).orElseThrow(() -> new ResourceNotFoundException("Prescription was not found."))
                : prescriptions.findById(id).orElseThrow(() -> new ResourceNotFoundException("Prescription was not found."));
    }

    private AppUser user(String email) { return users.findByEmailIgnoreCase(email).orElseThrow(() -> new ResourceNotFoundException("Account was not found.")); }
    private PrescriptionResponse response(Prescription prescription) {
        return new PrescriptionResponse(prescription.getId(), prescription.getFileName(), prescription.getStatus(), prescription.getReviewNote(), prescription.getUploadedAt());
    }
}
