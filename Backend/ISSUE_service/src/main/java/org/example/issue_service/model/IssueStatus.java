package org.example.issue_service.model;

public enum IssueStatus {

    CREATED,        // Issue just created by citizen

    DUPLICATE,      // Duplicate issue detected

    ASSIGNED,       // Authorities assigned (ward member, engineer, workers)

    AI_VERIFIED,    // AI verified issue type/severity

    COMPLETION_PENDING, // Waiting for AI verification of completion proof

    REJECTED,       // AI rejected (invalid issue)

    IN_PROGRESS,    // Work started by worker

    RESOLVED,       // Worker marked as completed

    ESCALATED,      // SLA missed → escalated

    CLOSED          // Final state after validation
}