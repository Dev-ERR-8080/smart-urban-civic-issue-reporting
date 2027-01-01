package org.example.issue_service.service;

import org.example.issue_service.clients.ProfileClient;
import org.example.issue_service.model.DTO.*;
import org.example.issue_service.model.Issue;
import org.example.issue_service.model.IssueStatus;
import org.example.issue_service.repository.IssueRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Metrics;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.aggregation.ConditionalOperators;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class IssueService {

    private final IssueRepository issueRepository;
    private final MongoTemplate mongoTemplate;
    private final ProfileClient profileClient;
    private final RabbitTemplate rabbitTemplate;

    public IssueService(IssueRepository issueRepository, MongoTemplate mongoTemplate, ProfileClient profileClient, RabbitTemplate rabbitTemplate) {
        this.issueRepository = issueRepository;
        this.mongoTemplate = mongoTemplate;
        this.profileClient = profileClient;
        this.rabbitTemplate = rabbitTemplate;
    }

    public Boolean checkForDuplicates(Issue newIssue) {

        Distance radius = new Distance(0.02, Metrics.KILOMETERS);

        List<Issue> nearbyIssues = issueRepository.findByLocationNear(
                newIssue.getLocation(),
                radius
        );

        // Remove self if exists
        nearbyIssues.removeIf(issue -> issue.getId().equals(newIssue.getId()));

        if (nearbyIssues.isEmpty()) {
            return false;
        }

        // Optional: filter by type/category
        List<Issue> similarIssues = nearbyIssues.stream()
                .filter(issue -> issue.getIssueType().equals(newIssue.getIssueType()))
                .toList();

        return !similarIssues.isEmpty();
    }

    public List<WardStats> getAggregatedWardStats() {

        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.group("wardId")
                        .count().as("totalIssues")
                        .sum(
                                ConditionalOperators.when(
                                        Criteria.where("status").is("PENDING")
                                ).then(1).otherwise(0)
                        ).as("pendingCount")
                        .sum(
                                ConditionalOperators.when(
                                        Criteria.where("status").is("RESOLVED")
                                ).then(1).otherwise(0)
                        ).as("resolvedCount"),

                Aggregation.project("totalIssues", "pendingCount", "resolvedCount")
                        .and("_id").as("wardName")
        );

        AggregationResults<WardStats> results =
                mongoTemplate.aggregate(aggregation, "issues", WardStats.class);

        return results.getMappedResults();
    }


    @RabbitListener(queues = "ai.issue.response.queue")
    public void handleAIVerificationResponse(Map<String, Object> message) {

        String issueId = message.get("issueId").toString();
        Map<String, Object> result = (Map<String, Object>) message.get("result");

        Issue issue = issueRepository.findById(issueId).orElseThrow();

        if ("success".equals(result.get("status"))) {
            issue.setStatus(IssueStatus.AI_VERIFIED);
        }else {
            issue.setStatus(IssueStatus.REJECTED);
            Map<String, Object> res = new HashMap<>();

            message.put("issueId", issue.getId());
            message.put("type", "REJECTION");
            message.put("reason", result.get("reason"));
            message.put("message", "Issue submission is rejected");

            rabbitTemplate.convertAndSend(
                    "notification.exchange",
                    "notify.escalation",
                    res
            );
        }

        Map<String, Object> verdict = (Map<String, Object>) result.get("final_verdict");

        issue.setPriority((Integer) verdict.get("priority"));

        issueRepository.save(issue);
    }

    @RabbitListener(queues = "ai.completion.response.queue")
    public void handleAISubmissionResponse(Map<String, Object> message) {

        String issueId = message.get("issueId").toString();
        Map<String, Object> result = (Map<String, Object>) message.get("result");

        Issue issue = issueRepository.findById(issueId).orElseThrow();

        if ("true".equals(result.get("is_resolved").toString())) {
            issue.setStatus(IssueStatus.RESOLVED);
        } else {
            issue.setStatus(IssueStatus.REJECTED);
            Map<String, Object> res = new HashMap<>();

            message.put("issueId", issue.getId());
            message.put("type", "REJECTION");
            message.put("reason", result.get("reason"));
            message.put("message", "Issue submission is rejected");

            rabbitTemplate.convertAndSend(
                    "notification.exchange",
                    "notify.escalation",
                    res
            );
        }

        Map<String, Object> verdict = (Map<String, Object>) result.get("final_verdict");

        issue.setAiConfidence(Double.valueOf(verdict.get("confidence").toString()));
        issue.setAiReasoning((String) result.get("reason"));

        issueRepository.save(issue);
    }

    public UserDashboardResponse getUserDashboard(Long userId) {

        long pending = issueRepository.countByReporterIdAndStatusIn(
                userId, List.of(IssueStatus.ASSIGNED,IssueStatus.COMPLETION_PENDING, IssueStatus.IN_PROGRESS)
        );

        long reported = issueRepository.countByReporterIdAndStatusIn(
                userId, List.of(IssueStatus.CREATED,IssueStatus.AI_VERIFIED)
        );

        long delayed = issueRepository.countByReporterIdAndStatusIn(
                userId, List.of(IssueStatus.ESCALATED)
        );

        long duplicates = issueRepository.countByReporterIdAndStatusIn(
                userId, List.of(IssueStatus.DUPLICATE)
        );

        long resolved = issueRepository.countByReporterIdAndStatusIn(
                userId, List.of(IssueStatus.RESOLVED)
        );

//        System.out.println(userId);
        List<Issue> issues = issueRepository
                .findByReporterIdOrderByCreatedAtDesc(userId);

        return new UserDashboardResponse(reported, duplicates, pending, delayed, resolved, issues);
    }

    public WorkerStartResponse startWork(String issueId, WorkerStartRequest request) {



        // Worker location
        GeoJsonPoint workerPoint = new GeoJsonPoint(
                request.getLongitude(),
                request.getLatitude()
        );

        // 🔥 Threshold = 50 meters
        Distance radius = new Distance(0.05, Metrics.KILOMETERS);

        // Mongo Geo Query
        List<Issue> nearby = issueRepository.findByIdAndLocationNear(
                issueId,
                workerPoint,
                radius
        );

        // Fetch issue separately (for distance calc)
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found"));

        if(!issue.getAssignedWorkersIds().contains(request.getWorkerId())){
            return new WorkerStartResponse(
                    false,
                    "You are not assigned for this work.",
                    0,
                    issue.getStatus().name()
            );
        }

        double distance = calculateDistanceMeters(
                issue.getLocation().getY(),
                issue.getLocation().getX(),
                request.getLatitude(),
                request.getLongitude()
        );

        if (nearby.isEmpty()) {
            return new WorkerStartResponse(
                    false,
                    "You are too far from the issue. Move closer.",
                    distance,
                    issue.getStatus().name()
            );
        }

        // ✅ If near → update
        issue.setStatus(IssueStatus.IN_PROGRESS);
//        issue.setAssignedWorkerId(request.getWorkerId());
//        set as attendance
        issueRepository.save(issue);

        return new WorkerStartResponse(
                true,
                "Work started successfully",
                distance,
                IssueStatus.IN_PROGRESS.name()
        );
    }

    private double calculateDistanceMeters(
            double lat1, double lon1,
            double lat2, double lon2) {

        final int R = 6371000; // Earth radius in meters

        double latRad1 = Math.toRadians(lat1);
        double latRad2 = Math.toRadians(lat2);
        double deltaLat = Math.toRadians(lat2 - lat1);
        double deltaLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(latRad1) * Math.cos(latRad2)
                * Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }

    public IssuePlanningResponse planIssue(String issueId, IssuePlanningRequest request) {

        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found"));

        // ✅ Planning
        issue.setAssignedWorkersIds(request.getWorkerIds());
        issue.setEngineerEstimatedHours(request.getEstimatedHours());

        // ✅ Update status
        issue.setStatus(IssueStatus.ASSIGNED);

        issueRepository.save(issue);
        return new IssuePlanningResponse(
                issue.getId(),
                issue.getStatus().name(),
                issue.getPriority(),
                issue.getAssignedWorkersIds().size()
        );
    }

    public WorkersUpdateResponse updateWorkers(String issueId, UpdateWorkersRequest request) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found"));

        if (issue.getStatus() == IssueStatus.CLOSED ||
                issue.getStatus() == IssueStatus.RESOLVED || issue.getStatus() == IssueStatus.DUPLICATE || issue.getStatus() == IssueStatus.REJECTED) {
            throw new RuntimeException("Cannot update workers at this stage");
        }
        // ✅ Assign engineer (optional but recommended)
        issue.setAssignedEngineerId(request.getEngineerId());

        // ✅ Validate workers (Feign call)
        List<AuthorityResponse> authorities =
                profileClient.getAuthoritiesByWard(issue.getWardId());

        Set<Long> validWorkers = authorities.stream()
                .filter(a -> a.getRole().name().equals("WORKER"))
                .map(AuthorityResponse::getId)
                .collect(Collectors.toSet());

        for (Long workerId : request.getWorkerIds()) {
            if (!validWorkers.contains(workerId)) {
                throw new RuntimeException("Invalid worker: " + workerId);
            }
        }

        // ✅ Update worker list
        issue.setAssignedWorkersIds(request.getWorkerIds());

        if (issue.getStatus() == IssueStatus.AI_VERIFIED ||
                issue.getStatus() == IssueStatus.IN_PROGRESS) {
            issue.setStatus(IssueStatus.ASSIGNED);
        }
        if (request.getWorkerIds() == null || request.getWorkerIds().isEmpty()) {
            throw new RuntimeException("At least one worker required");
        }
        issueRepository.save(issue);
        return new WorkersUpdateResponse(
                issueId,
                issue.getStatus(),
                issue.getAssignedWorkersIds()
        );
    }

    public List<WorkerIssueResponse> getIssuesForWorker(Long workerId) {

        List<Issue> issues = issueRepository.findByAssignedWorkersIdsContains(workerId);

        return issues.stream().map(issue -> new WorkerIssueResponse(
                issue.getId(),
                issue.getDescription(),
                issue.getStatus().name(),
                issue.getImageUrl(),
                issue.getLocation(),
                issue.getAddress()
        )).toList();
    }
}