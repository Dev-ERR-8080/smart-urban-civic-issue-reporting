package org.example.issue_service.model.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IssuePlanningResponse {

    private String issueId;
    private String status;
    private Integer priority;
    private int assignedWorkers;
}
