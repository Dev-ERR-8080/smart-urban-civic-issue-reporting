package org.example.issue_service.model.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.issue_service.model.IssueType;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IssueRequest {
    private Long reporterId;
    private String description;
    private Double latitude;
    private Double longitude;
    private IssueType issueType;
}