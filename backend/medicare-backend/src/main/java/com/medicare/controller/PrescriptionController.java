package com.medicare.controller;

import java.util.List;
import com.medicare.dto.ApiDtos.PrescriptionFileResponse;
import com.medicare.dto.ApiDtos.PrescriptionResponse;
import com.medicare.dto.ApiDtos.PrescriptionReviewRequest;
import com.medicare.service.PrescriptionService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {
    private final PrescriptionService prescriptions;
    public PrescriptionController(PrescriptionService prescriptions) { this.prescriptions = prescriptions; }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE) @PreAuthorize("hasAuthority('ROLE_CUSTOMER')")
    public ResponseEntity<PrescriptionResponse> upload(@AuthenticationPrincipal Jwt jwt, @RequestPart("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED).body(prescriptions.upload(jwt.getSubject(), file));
    }

    @GetMapping @PreAuthorize("hasAnyAuthority('ROLE_CUSTOMER', 'ROLE_PHARMACIST', 'ROLE_ADMIN')")
    public List<PrescriptionResponse> getAll(@AuthenticationPrincipal Jwt jwt) {
        String role = jwt.getClaimAsString("role");
        return "ROLE_CUSTOMER".equals(role) ? prescriptions.findForUser(jwt.getSubject()) : prescriptions.findAll();
    }

    @GetMapping("/{id}") @PreAuthorize("hasAnyAuthority('ROLE_CUSTOMER', 'ROLE_PHARMACIST', 'ROLE_ADMIN')")
    public PrescriptionResponse getById(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return prescriptions.find(jwt.getSubject(), jwt.getClaimAsString("role"), id);
    }

    @GetMapping("/{id}/file") @PreAuthorize("hasAnyAuthority('ROLE_CUSTOMER', 'ROLE_PHARMACIST', 'ROLE_ADMIN')")
    public ResponseEntity<byte[]> download(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        PrescriptionFileResponse file = prescriptions.download(jwt.getSubject(), jwt.getClaimAsString("role"), id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(file.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline().filename(file.fileName()).build().toString())
                .body(file.contents());
    }

    @PatchMapping("/{id}/review") @PreAuthorize("hasAnyAuthority('ROLE_PHARMACIST', 'ROLE_ADMIN')")
    public PrescriptionResponse review(@PathVariable Long id, @Valid @RequestBody PrescriptionReviewRequest request) {
        return prescriptions.review(id, request);
    }
}
