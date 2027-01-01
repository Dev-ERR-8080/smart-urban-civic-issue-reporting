package org.example.issue_service.model.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.issue_service.model.Issue;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDashboardResponse {

    private long reportedCount;
    private long duplicatesCount;
    private long pendingCount;
    private long delayedCount;
    private long resolvedCount;
    private List<Issue> issues;
}
