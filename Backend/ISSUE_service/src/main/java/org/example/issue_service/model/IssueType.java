package org.example.issue_service.model;

import lombok.Getter;

@Getter
public enum IssueType {
    POTHOLE(72),         // 3 days
    GARBAGE(24),         // 1 day
    STREETLIGHT(48),     // 2 days
    WATER_LEAKAGE(12),   // 12 hours
    DRAINAGE_BLOCK(36),  // 1.5 days
    ILLEGAL_DUMPING(48),
    OTHER(48);

    private final int defaultSlaHours;

    IssueType(int defaultSlaHours) {
        this.defaultSlaHours = defaultSlaHours;
    }
}