package com.quillance.smart_hr_recruitment_platform.controller;

import com.quillance.smart_hr_recruitment_platform.entity.DocumentRecord;
import com.quillance.smart_hr_recruitment_platform.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final FileStorageService fileStorageService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentRecord> uploadDocument(
            Authentication authentication,
            @RequestParam(defaultValue = "RESUME") String documentType,
            @RequestPart("file") MultipartFile file
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(fileStorageService.storeFile(authentication.getName(), documentType, file));
    }

    @GetMapping("/me")
    public ResponseEntity<List<DocumentRecord>> getMyDocuments(Authentication authentication) {
        return ResponseEntity.ok(fileStorageService.getMyDocuments(authentication.getName()));
    }
}