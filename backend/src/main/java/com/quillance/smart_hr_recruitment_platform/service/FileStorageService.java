package com.quillance.smart_hr_recruitment_platform.service;

import com.quillance.smart_hr_recruitment_platform.entity.Candidate;
import com.quillance.smart_hr_recruitment_platform.entity.DocumentRecord;
import com.quillance.smart_hr_recruitment_platform.repository.CandidateRepository;
import com.quillance.smart_hr_recruitment_platform.repository.DocumentRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileStorageService {

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    private final DocumentRecordRepository documentRepository;
    private final CandidateRepository candidateRepository;

    @Transactional
    public DocumentRecord storeFile(String ownerEmail, String documentType, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File must not be empty");
        }

        String normalizedEmail = ownerEmail.toLowerCase().trim();
        String normalizedType = (documentType != null && !documentType.isBlank())
                ? documentType.trim().toUpperCase()
                : "RESUME";

        String originalName = (file.getOriginalFilename() != null)
                ? Paths.get(file.getOriginalFilename()).getFileName().toString()
                : "uploaded_file";

        String safeFileName = UUID.randomUUID() + "_" + originalName.replaceAll("[^a-zA-Z0-9._-]", "_");

        try {
            Path targetDir = Paths.get(uploadDir, normalizedType.toLowerCase()).toAbsolutePath().normalize();
            Files.createDirectories(targetDir);
            Path targetPath = targetDir.resolve(safeFileName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            DocumentRecord record = DocumentRecord.builder()
                    .ownerEmail(normalizedEmail)
                    .documentType(normalizedType)
                    .fileName(originalName)
                    .filePath(targetPath.toString())
                    .contentType(file.getContentType())
                    .fileSize(file.getSize())
                    .build();

            DocumentRecord saved = documentRepository.save(record);

            if ("RESUME".equals(normalizedType)) {
                candidateRepository.findByEmail(normalizedEmail).ifPresent((Candidate c) -> {
                    c.setResumeFileName(originalName);
                    c.setResumeFilePath(targetPath.toString());
                    candidateRepository.save(c);
                });
            }

            return saved;
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to store file: " + ex.getMessage(), ex);
        }
    }

    public List<DocumentRecord> getMyDocuments(String email) {
        return documentRepository.findByOwnerEmailIgnoreCaseOrderByUploadedAtDesc(email.toLowerCase().trim());
    }
}