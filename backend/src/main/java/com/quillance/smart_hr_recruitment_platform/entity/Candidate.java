package com.quillance.smart_hr_recruitment_platform.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "candidates", indexes = {
        @Index(name = "idx_candidates_email", columnList = "email", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(length = 25)
    private String phone;

    @Column(length = 250)
    private String education;

    @Column(length = 500)
    private String skills;

    @Column(length = 120)
    private String experience;

    @Column(precision = 12, scale = 2)
    private BigDecimal expectedSalary;

    @Column(length = 120)
    private String preferredRole;

    @Column(length = 300)
    private String resumeFileName;

    @Column(length = 500)
    private String resumeFilePath;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}