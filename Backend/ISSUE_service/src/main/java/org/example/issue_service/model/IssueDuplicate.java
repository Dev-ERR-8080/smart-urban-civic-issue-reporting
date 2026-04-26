package org.example.issue_service.model;

import lombok.Data;
import lombok.Generated;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "issue_duplicates")
@Data
public class IssueDuplicate {

    @Id
    private Long id;

    // 🔗 Link to original issue
    private String originalIssueId;

    // 👤 Who reported duplicate
    private String reporterId;

    // 📍 Location of duplicate report
    private GeoJsonPoint location;

    // 📝 Optional description
    private String description;

    // 🖼️ Optional image (important for AI)
    private String imageUrl;

    // 🧠 AI similarity score (optional but powerful)
    private Double similarityScore;

    // 🕒 Timestamp
    private LocalDateTime createdAt;
}