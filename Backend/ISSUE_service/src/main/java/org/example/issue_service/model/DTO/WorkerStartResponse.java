package org.example.issue_service.model.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkerStartResponse {

    private boolean allowed;
    private String message;
    private double distanceMeters;
    private String issueStatus;
}