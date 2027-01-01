package org.example.issue_service.repository;

import org.example.issue_service.model.Issue;
import org.example.issue_service.model.IssueStatus;
import org.springframework.data.geo.Distance;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

import java.time.LocalDateTime;
import java.util.List;

public interface IssueRepository extends MongoRepository<Issue, String> {

    // Finds issues within a specific distance of a point
    // This is the core of your "Lat/Long Clustering"
    List<Issue> findByLocationNear(GeoJsonPoint location, Distance distance);

    // Find unresolved duplicates of the same type in the same area
    List<Issue> findByIdAndLocationNear(
            String issueId,
            GeoJsonPoint location,
            Distance distance
    );

    List<Issue> findByStatusAndDeadlineBefore(IssueStatus status, LocalDateTime now);

    Long countByReporterIdAndStatusIn(Long reporterId, List<IssueStatus> status);

    List<Issue> findByReporterIdOrderByCreatedAtDesc(Long reporterId);

    List<Issue> findByAssignedWorkersIdsContains(Long workerId);

    long countByAssignedEngineerIdAndStatusIn(Long engineerId, List<IssueStatus> statuses);
}
