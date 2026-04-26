package org.example.issue_service.model.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkerIssueResponse {

    private String issueId;
    private String description;
    private String status;
    private String imageUrl;

    private GeoJsonPoint latitude;
    private String address;
}

