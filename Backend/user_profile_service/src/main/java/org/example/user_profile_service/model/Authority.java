package org.example.user_profile_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "authorities",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"email"}),
                @UniqueConstraint(columnNames = {"phone"})
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Authority {

    @Id
    @Column(nullable = false, unique = true)
    private Long id;

    // Basic Info
    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, unique = true)
    private String phone;

    // Role
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    // Ward Mapping
    @Column(nullable = false)
    private String wardId;

    // Status
    @Column(nullable = false)
    private Boolean active = true;

    // Audit Fields
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}