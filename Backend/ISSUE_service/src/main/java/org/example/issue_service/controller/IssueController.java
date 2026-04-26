package org.example.issue_service.controller;


import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import org.example.issue_service.model.DTO.*;
import org.example.issue_service.model.Issue;
import org.example.issue_service.service.IssueManagementService;
import org.example.issue_service.service.IssueService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/issues")
public class IssueController {

    private final IssueManagementService issueManagementService;
    private final IssueService issueService;

    public IssueController(IssueManagementService issueManagementService, IssueService issueService) {
        this.issueManagementService = issueManagementService;
        this.issueService = issueService;
    }

    @PostMapping(consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public ResponseEntity<?> reportIssue(
            @RequestPart("metadata")
            @Parameter(content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE))
            IssueRequest request,
            @RequestPart("image")
            MultipartFile image) {

                try {
                    IssueResponse savedIssue = issueManagementService.createIssue(request, image);
                    return ResponseEntity.ok(savedIssue);
                } catch (RuntimeException e) {
                    return ResponseEntity.status(403).body(e.getMessage());
                } catch (Exception e) {
                    return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
                }
    }

    @GetMapping("/analytics/performance")
    public List<WardStats> getWardPerformance() {
        // MongoDB Aggregation: Count issues per ward, grouped by status
        // This tells the Collector which Ward Leader is falling behind.
        return issueService.getAggregatedWardStats();
    }

    @GetMapping("/user/{userId}/dashboard")
    public ResponseEntity<UserDashboardResponse> getUserDashboard(
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(issueService.getUserDashboard(userId));
    }

    @PostMapping("/{issueId}/worker/start")
    public ResponseEntity<WorkerStartResponse> startWork(
            @PathVariable String issueId,
            @RequestBody WorkerStartRequest request
    ) {
        return ResponseEntity.ok(issueService.startWork(issueId, request));
    }

    @PostMapping("/{issueId}/worker/submit")
    public ResponseEntity<String> submitWork(
            @PathVariable String issueId,
            @RequestPart("data") WorkerSubmitRequest request,
            @RequestPart("file") MultipartFile file
    ) {
        try {
            issueManagementService.submitWork(issueId, request, file);
            return ResponseEntity.ok("Submitted for AI verification");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @PutMapping("/{issueId}/plan")
    public ResponseEntity<IssuePlanningResponse> planIssue(
            @PathVariable String issueId,
            @RequestBody IssuePlanningRequest request
    ) {
        return ResponseEntity.ok(issueService.planIssue(issueId, request));
    }

    @PutMapping("/{issueId}/workers")
    public ResponseEntity<WorkersUpdateResponse> updateWorkers(
            @PathVariable String issueId,
            @RequestBody UpdateWorkersRequest request
    ) {
        WorkersUpdateResponse issue = issueService.updateWorkers(issueId, request);

        return ResponseEntity.ok(
                new WorkersUpdateResponse(
                        issue.getIssueId(),
                        issue.getStatus(),
                        issue.getAssignedWorkers()
                )
        );
    }

    @GetMapping("/worker/{workerId}")
    public ResponseEntity<List<WorkerIssueResponse>> getWorkerIssues(
            @PathVariable Long workerId
    ) {
        return ResponseEntity.ok(issueService.getIssuesForWorker(workerId));
    }


}
