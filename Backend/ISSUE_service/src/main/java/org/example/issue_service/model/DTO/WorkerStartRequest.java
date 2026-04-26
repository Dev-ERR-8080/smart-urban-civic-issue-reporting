package org.example.issue_service.model.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkerStartRequest {
    private Long workerId;
    private Double latitude;
    private Double longitude;
    private String message;
}
