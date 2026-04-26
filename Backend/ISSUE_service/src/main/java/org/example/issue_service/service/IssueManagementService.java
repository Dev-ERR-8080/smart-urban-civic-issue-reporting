package org.example.issue_service.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.uber.h3core.H3Core;
import org.example.issue_service.clients.ProfileClient;
import org.example.issue_service.model.DTO.*;
import org.example.issue_service.model.Issue;
import org.example.issue_service.model.IssueStatus;
import org.example.issue_service.model.IssueType;
import org.example.issue_service.model.Role;
import org.example.issue_service.repository.IssueDuplicateRepository;
import org.example.issue_service.repository.IssueRepository;
import org.example.issue_service.repository.WardMappingRepository;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.example.issue_service.config.RabbitMQConfig;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.example.issue_service.model.Role.*;

@Service
public class IssueManagementService {

    private final IssueRepository issueRepository;
    private final ProfileClient profileClient;
    private final CloudinaryService cloudinaryService; // You'll need to implement this
    private final RabbitTemplate rabbitTemplate;
    private final MongoTemplate mongoTemplate;
    private final IssueService issueService;
    private final WardMappingRepository wardRepo;
    private final IssueDuplicateRepository duplicateRepository;

    public IssueManagementService(IssueRepository issueRepository, ProfileClient profileClient, CloudinaryService cloudinaryService, RabbitTemplate rabbitTemplate, MongoTemplate mongoTemplate, IssueService issueService, WardMappingRepository wardRepo, IssueDuplicateRepository duplicateRepository) {
        this.issueRepository = issueRepository;
        this.profileClient = profileClient;
        this.cloudinaryService = cloudinaryService;
        this.rabbitTemplate = rabbitTemplate;
        this.mongoTemplate = mongoTemplate;
        this.issueService = issueService;
        this.wardRepo = wardRepo;
        this.duplicateRepository = duplicateRepository;
    }

    //    public IssueResponse createIssue(IssueRequest request, MultipartFile file) throws Exception {
//        // 1. Gatekeeper Check
//        if (!profileClient.getStatusOfUserProfile(request.getReporterId())) {
//            throw new RuntimeException("Profile incomplete. Please add phone and address.");
//        }
//
//        // 2. Cloudinary Upload (Paper Objective: Media Storage) [cite: 16, 134, 210]
//        String imageUrl = cloudinaryService.uploadImage(file);
//
//        // 3. Automated Geolocation (Paper Objective: Geotagging) [cite: 86, 135]
//        GeoJsonPoint location = new GeoJsonPoint(request.getLongitude(), request.getLatitude());
//
//        // 4. Automated Ward Detection (Your automation goal)
//        String wardName = getWardByLocation(request.getLatitude(), request.getLongitude());
//        LocalDateTime deadline = calculateDeadline(request.getIssueType());
//
//        //5. Duplicate detection
//        Issue tempIssue = new Issue();
//        tempIssue.setLocation(location);
//        tempIssue.setIssueType(request.getIssueType());
//
//        boolean isDuplicate = issueService.checkForDuplicates(tempIssue);
//        if(isDuplicate){
//            return new IssueResponse(
//                    null,
//                    "DUPLICATE",
//                    "Similar issue is already reported nearby"
//            );
//        }
//
//        List<AuthorityResponse> authorities =
//                profileClient.getAuthoritiesByWard(wardId);
//        // 6. Initialize Issue
//        Issue issue = new Issue();
//        issue.setReporterId(request.getReporterId());
//        issue.setImageUrl(imageUrl);
//        issue.setIssueType(request.getIssueType());
//        issue.setDeadline(deadline);
//        issue.setLocation(location);
//        issue.setWardId(wardName);
//        issue.setDescription(request.getDescription());
//
//        Issue savedIssue = issueRepository.save(issue);
//
//
//        // 6. Push to RabbitMQ for AI Verification [cite: 37, 84, 160]
//        Map<String, Object> aiMessage = new HashMap<>();
//        aiMessage.put("issueId", savedIssue.getId());
//        aiMessage.put("imageUrl", imageUrl);
//
//        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY, aiMessage);
//
//        return new IssueResponse(
//                savedIssue.getId(),
//                savedIssue.getStatus(),
//                "Saved the issue successfully"
//        );
//    }

    public IssueResponse createIssue(IssueRequest request, MultipartFile file) throws Exception {

        // 1. Profile Check
        if (!profileClient.getStatusOfUserProfile(request.getReporterId())) {
            throw new RuntimeException("Profile incomplete.");
        }

        // 2. Upload Image
        String imageUrl = cloudinaryService.uploadImage(file);

        // 3. Location
        GeoJsonPoint location = new GeoJsonPoint(
                request.getLongitude(),
                request.getLatitude()
        );

        // 4. Ward Detection
        String wardId = getWardByLocation(
                request.getLatitude(),
                request.getLongitude()
        );

        LocalDateTime deadline = calculateDeadline(request.getIssueType());

        Issue tempIssue = new Issue();
        tempIssue.setReporterId(request.getReporterId());
        tempIssue.setImageUrl(imageUrl);
        tempIssue.setLocation(location);
        tempIssue.setIssueType(request.getIssueType());

        boolean isDuplicate = issueService.checkForDuplicates(tempIssue);
        if(isDuplicate){
            tempIssue.setStatus(IssueStatus.DUPLICATE);
            issueRepository.save(tempIssue);
            return new IssueResponse(
                    null,
                    "DUPLICATE",
                    "Similar issue is already reported nearby"
            );
        }

        // 🔥 5. CALL AUTHORITY SERVICE (Feign)
        List<AuthorityResponse> authorities =
                profileClient.getAuthoritiesByWard(wardId);

        Long wardMemberId = authorities.stream()
                .filter(a -> a.getRole() == Role.WARD_MEMBER)
                .map(AuthorityResponse::getId)
                .findFirst()
                .orElse(null);

        List<Long> availableEngineers = authorities.stream()
                .filter(a -> a.getRole() == Role.JUNIOR_ENGINEER)
                .map(AuthorityResponse::getId)
                .toList();

        // 🔥 6. Assign Roles
        Long selectedEngineerId = null;
        if (!availableEngineers.isEmpty()) {
            if (availableEngineers.size() == 1) {
                selectedEngineerId = availableEngineers.get(0);
            } else {
                selectedEngineerId = findLeastLoadedEngineer(availableEngineers);
            }
        }
        List<Long> workerIds = new ArrayList<>();


        // 7. Create Issue
        Issue issue = new Issue();
        issue.setReporterId(request.getReporterId());
        issue.setImageUrl(imageUrl);
        issue.setLocation(location);
        issue.setStatus(IssueStatus.CREATED);
        issue.setWardId(wardId);
        issue.setDeadline(deadline);
        issue.setDescription(request.getDescription());
        issue.setIssueType(request.getIssueType());


        // 🔥 Assign Authorities
        issue.setAssignedWardMemberId(wardMemberId);
        issue.setAssignedEngineerId(selectedEngineerId);
        issue.setAssignedWorkersIds(workerIds);

        // 8. Save
        Issue savedIssue = issueRepository.save(issue);

        // 9. Send to RabbitMQ
        Map<String, Object> aiMessage = new HashMap<>();
        aiMessage.put("issueId", savedIssue.getId());
        aiMessage.put("imageUrl", imageUrl);
        aiMessage.put("issueType", request.getIssueType());

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.ROUTING_KEY,
                aiMessage
        );

        return new IssueResponse(
                savedIssue.getId(),
                "CREATED",
                "Issue created and assigned successfully"
        );
    }

    public String getWardByLocation(double lat, double lon) throws Exception {
        H3Core h3 = H3Core.newInstance();

        // 1. Convert the citizen's GPS to a Resolution 9 H3 Address
        System.out.println("Lat: " + lat + ", Lon: " + lon);
        String h3Address = h3.latLngToCellAddress(lat, lon, 9);
        System.out.println("Generated H3: " + h3Address);
        // 2. Query MongoDB for the mapping
        Query query = new Query(Criteria.where("_id").is(h3Address));
        WardMapping mapping = mongoTemplate.findOne(query, WardMapping.class, "wardMapping");

        // 3. Return the Ward Name (or a default if outside boundaries)
        return (mapping != null) ? mapping.getWardName() : "OUTSIDE_SERVICE_AREA";
    }

    private LocalDateTime calculateDeadline(IssueType issueType) {
        return LocalDateTime.now().plusHours(issueType.getDefaultSlaHours());
    }

    public void submitWork(String issueId, WorkerSubmitRequest request, MultipartFile afterImage) throws Exception {

        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found"));

        // ✅ Upload AFTER image
        String afterImageUrl = cloudinaryService.uploadImage(afterImage);

        // ✅ Save data
        issue.setAfterImageUrl(afterImageUrl);
        issue.setStatus(IssueStatus.COMPLETION_PENDING);
        issueRepository.save(issue);

        // 🚀 Send to AI via RabbitMQ
        Map<String, Object> aiMessage = new HashMap<>();
        aiMessage.put("issueId", issue.getId());
        aiMessage.put("beforeImage", issue.getImageUrl());
        aiMessage.put("afterImage", afterImageUrl);

        MessageProperties props = new MessageProperties();
        props.setCorrelationId(issueId);

        Message message = new Message(
                new ObjectMapper().writeValueAsBytes(aiMessage),
                props
        );
        rabbitTemplate.convertAndSend(
                "ai.verification.exchange",
                "ai.verify.completion",
                aiMessage
        );
    }

    private Long findLeastLoadedEngineer(List<Long> engineerIds) {
        List<IssueStatus> activeStatuses = List.of(
                IssueStatus.CREATED,
                IssueStatus.AI_VERIFIED,
                IssueStatus.ASSIGNED,
                IssueStatus.IN_PROGRESS
        );

        Long bestEngineer = engineerIds.get(0);
        long minLoad = Long.MAX_VALUE;

        for (Long id : engineerIds) {
            long currentLoad = issueRepository.countByAssignedEngineerIdAndStatusIn(id, activeStatuses);
            if (currentLoad < minLoad) {
                minLoad = currentLoad;
                bestEngineer = id;
            }
        }
        return bestEngineer;
    }

}