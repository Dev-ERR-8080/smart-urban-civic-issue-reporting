package org.example.issue_service.model.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.issue_service.model.IssueStatus;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkersUpdateResponse {

    private String issueId;
    private IssueStatus status;
    private List<Long> assignedWorkers;
}
