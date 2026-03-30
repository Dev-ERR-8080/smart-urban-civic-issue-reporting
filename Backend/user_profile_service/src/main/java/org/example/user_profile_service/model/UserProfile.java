package org.example.user_profile_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "user_profiles")
public class UserProfile {
    @Id
    @Column(nullable = false, unique = true)
    private Long userId;

    private String username;
    private String fullName;
    private Long phoneNumber;
    private String address;

    private String pfpUrl;

    @Column(length = 10)
    private String preferredLanguage; // For multilingual accessibility

    private Integer totalReportsSubmitted = 0; // Replaces chess rating

    public boolean isProfileComplete() {
        return phoneNumber != null && address != null;
    }
}