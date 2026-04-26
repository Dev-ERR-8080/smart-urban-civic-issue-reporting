package org.example.issue_service.model.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IssuePlanningRequest {

    private Long engineerId;
    private List<Long> workerIds;
    private Integer estimatedHours;
}
