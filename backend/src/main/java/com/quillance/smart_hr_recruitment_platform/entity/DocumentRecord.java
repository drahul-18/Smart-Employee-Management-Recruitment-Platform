package com.quillance.smart_hr_recruitment_platform.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String ownerEmail;

    @Column(nullable = false, length = 40)
    private String documentType; // RESUME, PROFILE_PHOTO, ID_PROOF, OFFER_LETTER

    @Column(nullable = false, length = 255)
    private String fileName;

    @Column(nullable = false, length = 500)
    private String filePath;

    @Column(length = 120)
    private String contentType;

    private Long fileSize;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant uploadedAt;
}