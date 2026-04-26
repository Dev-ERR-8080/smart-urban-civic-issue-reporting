package org.example.issue_service.model;

import jakarta.ws.rs.DefaultValue;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;

@Data
@Document(collection = "issues")
@AllArgsConstructor
@NoArgsConstructor
public class Issue {
    @Id
    private String id; // MongoDB uses String/ObjectId by default

    private Long reporterId; // Links to your IAM/Profile Service [cite: 202]

    // This creates a 2dsphere index for geospatial queries
    @GeoSpatialIndexed(type = GeoSpatialIndexType.GEO_2DSPHERE)
    private GeoJsonPoint location;

    private String address; // Textual address for reference
    private String imageUrl; // Cloudinary link [cite: 134, 210]
    private String afterImageUrl;
    private String description;

    private IssueType issueType; // Populated by AI Agent 1 [cite: 183]
    private Integer severityScore; // Populated by AI Agent 2 [cite: 168, 192]
    private String wardId; // Automatically detected via point-in-polygon


    private IssueStatus status;

    private LocalDateTime createdAt = LocalDateTime.now();

    // Add to your Issue.java
    private LocalDateTime deadline;
    private Integer escalationLevel = 0; // 0: Junior, 1: Senior, 2: Commissioner/Collector

    private Long assignedWardMemberId;
    private Long assignedEngineerId;
    private List<Long> assignedWorkersIds;
    private Integer engineerEstimatedHours;
    private boolean deadlineMissed = false;
    private LocalDateTime lastEscalationTime;

    private Integer priority=null;
    private Double aiConfidence; // Ai confidence that issue is resolved
    private String aiReasoning; // reason for above

}