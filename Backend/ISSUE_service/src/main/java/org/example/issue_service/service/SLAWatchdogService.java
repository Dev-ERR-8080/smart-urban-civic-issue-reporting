package org.example.issue_service.service;

import lombok.extern.slf4j.Slf4j;
import org.example.issue_service.clients.ProfileClient;
import org.example.issue_service.model.DTO.AuthorityResponse;
import org.example.issue_service.model.Issue;
import org.example.issue_service.model.IssueStatus;
import org.example.issue_service.model.IssueType;
import org.example.issue_service.repository.IssueRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class SLAWatchdogService {

    private final IssueRepository issueRepository;
    private final ProfileClient authorityClient;
    private final RabbitTemplate rabbitTemplate;

    public SLAWatchdogService(IssueRepository issueRepository,
                              ProfileClient authorityClient,
                              RabbitTemplate rabbitTemplate) {
        this.issueRepository = issueRepository;
        this.authorityClient = authorityClient;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedRate = 600000)
    public void monitorDeadlines() {

        log.info("SLA Watchdog running...");

        List<Issue> overdueIssues =
                issueRepository.findByStatusAndDeadlineBefore(
                        IssueStatus.RESOLVED,
                        LocalDateTime.now()
                );

        for (Issue issue : overdueIssues) {
            try {
                processIssue(issue);
            } catch (Exception e) {
                log.error("Error processing issue {}: {}", issue.getId(), e.getMessage());
            }
        }
    }

    private void processIssue(Issue issue) {

        // Mark deadline missed
        if (!issue.isDeadlineMissed()) {
            issue.setDeadlineMissed(true);
        }

        // Prevent too frequent escalation (cooldown 10 min)
        if (issue.getLastEscalationTime() != null &&
                issue.getLastEscalationTime().isAfter(LocalDateTime.now().minusMinutes(10))) {
            return;
        }

        // Prevent infinite escalation
        if (issue.getEscalationLevel() >= 3) {
            log.info("Max escalation reached for issue {}", issue.getId());
            return;
        }

        Long targetAuthorityId = getEscalationTarget(issue);

        if (targetAuthorityId == null) {
            log.warn("No authority found for escalation for issue {}", issue.getId());
            return;
        }

        // Send notification
        sendEscalationNotification(issue, targetAuthorityId);

        // Update issue
        issue.setEscalationLevel(issue.getEscalationLevel() + 1);
        issue.setLastEscalationTime(LocalDateTime.now());
        issue.setStatus(IssueStatus.ESCALATED);

        issueRepository.save(issue);

        log.info("🚨 Escalated issue {} to authority {}", issue.getId(), targetAuthorityId);
    }

    private Long getEscalationTarget(Issue issue) {

        switch (issue.getEscalationLevel()) {

            case 0:
                return issue.getAssignedEngineerId();

            case 1:
                return issue.getAssignedWardMemberId();

            case 2:
                // Fetch supervisors (collector level)
                List<AuthorityResponse> supervisors =
                        authorityClient.getSupervisorByAuthorityId(issue.getWardId());

                return supervisors.stream()
                        .filter(a -> a.getRole().name().equals("COLLECTOR"))
                        .map(AuthorityResponse::getId)
                        .findFirst()
                        .orElse(null);

            default:
                return null;
        }
    }

    private void sendEscalationNotification(Issue issue, Long authorityId) {

        Map<String, Object> message = new HashMap<>();

        message.put("issueId", issue.getId());
        message.put("authorityId", authorityId);
        message.put("type", "ESCALATION");
        message.put("level", issue.getEscalationLevel());
        message.put("message", "Issue deadline missed!");

        rabbitTemplate.convertAndSend(
                "notification.exchange",
                "notify.escalation",
                message
        );
    }
}