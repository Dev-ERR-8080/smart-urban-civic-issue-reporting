package org.example.user_profile_service.service;

import org.example.user_profile_service.model.Authority;
import org.example.user_profile_service.model.DTO.AuthorityCreateRequest;
import org.example.user_profile_service.model.DTO.AuthorityResponse;
import org.example.user_profile_service.model.Role;
import org.example.user_profile_service.repository.AuthorityProfileRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AuthorityProfileService {
    private final AuthorityProfileRepository repo;

    public AuthorityProfileService(AuthorityProfileRepository repo) {
        this.repo = repo;
    }
    public AuthorityResponse createAuthority(Authority authority) {
        Authority saved = repo.save(authority);
        return mapToDTO(saved);
    }

    // bulk register directly into profile DB
    public List<AuthorityResponse> createAuthorities(List<AuthorityCreateRequest> requests) {

        if (requests == null || requests.isEmpty()) {
            throw new RuntimeException("Request list cannot be empty");
        }

        // ✅ Extract emails & phones
        List<String> emails = requests.stream().map(AuthorityCreateRequest::getEmail).toList();
        List<String> phones = requests.stream().map(AuthorityCreateRequest::getPhone).toList();

        // ✅ DB BULK CHECK (ONLY 2 QUERIES 🔥)
        List<Authority> existingEmails = repo.findByEmailIn(emails);
        List<Authority> existingPhones = repo.findByPhoneIn(phones);

        Set<String> existingEmailSet = existingEmails.stream()
                .map(Authority::getEmail)
                .collect(Collectors.toSet());

        Set<String> existingPhoneSet = existingPhones.stream()
                .map(Authority::getPhone)
                .collect(Collectors.toSet());

        // ✅ In-request duplicate check
        Set<String> seenEmails = new HashSet<>();
        Set<String> seenPhones = new HashSet<>();

        List<Authority> toSave = new ArrayList<>();

        for (AuthorityCreateRequest req : requests) {

            // 🔥 Role validation
            if (!List.of(Role.WORKER, Role.JUNIOR_ENGINEER, Role.WARD_MEMBER)
                    .contains(req.getRole())) {
                throw new RuntimeException("Invalid role: " + req.getRole());
            }

            // 🔥 Request duplicate
            if (!seenEmails.add(req.getEmail())) {
                throw new RuntimeException("Duplicate email in request: " + req.getEmail());
            }

            if (!seenPhones.add(req.getPhone())) {
                throw new RuntimeException("Duplicate phone in request: " + req.getPhone());
            }

            // 🔥 DB duplicate
            if (existingEmailSet.contains(req.getEmail())) {
                throw new RuntimeException("Email already exists: " + req.getEmail());
            }

            if (existingPhoneSet.contains(req.getPhone())) {
                throw new RuntimeException("Phone already exists: " + req.getPhone());
            }

            Authority authority = new Authority();
            authority.setName(req.getName());
            authority.setEmail(req.getEmail());
            authority.setPhone(req.getPhone());
            authority.setRole(req.getRole());
            authority.setWardId(req.getWardId());
            authority.setActive(true);

            toSave.add(authority);
        }

        List<Authority> saved = repo.saveAll(toSave);

        return saved.stream()
                .map(a -> new AuthorityResponse(
                        a.getId(),
                        a.getName(),
                        a.getRole(),
                        a.getWardId()
                ))
                .toList();
    }

    @RabbitListener(queues = "authority.register.queue")
    public void handleAuthorityRegister(Map<String, Object> message) {
//        System.out.println("Received message"+message);
        Authority authority = new Authority();

        authority.setId(((Number) message.get("userId")).longValue()); // 🔥 SAME ID
        authority.setName((String) message.get("name"));
        authority.setEmail((String) message.get("email"));
        authority.setPhone((String) message.get("phone"));
        authority.setWardId((String) message.get("wardId"));
        authority.setRole(Role.valueOf((String) message.get("role")));
        authority.setActive(true);

        repo.save(authority);
    }

    // Get by ID
    public AuthorityResponse getAuthority(Long id) {
        Authority auth = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Authority not found"));
        return mapToDTO(auth);
    }

    // Get all
    public List<AuthorityResponse> getAll() {
        return repo.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    // Get by ward
    public List<AuthorityResponse> getByWard(String wardId) {
        return repo.findByWardId(wardId)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    // Get authority bundle for assignment
    public Map<String, Object> getAuthoritiesForWard(String wardId) {

        Authority wardMember = repo.findByRoleAndWardId(Role.WARD_MEMBER, wardId)
                .stream().findFirst().orElse(null);

        Authority engineer = repo.findByRoleAndWardId(Role.JUNIOR_ENGINEER, wardId)
                .stream().findFirst().orElse(null);

        List<Authority> workers = repo.findByRoleAndWardId(Role.WORKER, wardId);

        Map<String, Object> result = new HashMap<>();

        result.put("wardMember", wardMember != null ? mapToDTO(wardMember) : null);
        result.put("engineer", engineer != null ? mapToDTO(engineer) : null);
        result.put("workers",
                workers.stream().map(this::mapToDTO).toList()
        );

        return result;
    }

    // Supervisor logic (for escalation)
    public Authority findSupervisor(Long authorityId) {

        Authority current = repo.findById(authorityId)
                .orElseThrow(() -> new RuntimeException("Authority not found"));


        return switch (current.getRole()) {
            case WORKER ->
                    repo.findByRoleAndWardId(Role.JUNIOR_ENGINEER, current.getWardId())
                            .stream().findFirst().orElse(null);

            case JUNIOR_ENGINEER ->
                    repo.findByRoleAndWardId(Role.WARD_MEMBER, current.getWardId())
                            .stream().findFirst().orElse(null);

            case WARD_MEMBER ->
                    repo.findByRole(Role.COLLECTOR)
                            .stream().findFirst().orElse(null);

            default -> null;
        };
    }

    // Deactivate
    public void deactivate(Long id) {
        Authority auth = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Authority not found"));

        auth.setActive(false);
        repo.save(auth);
    }

    //helper function for mapping to DTO
    private AuthorityResponse mapToDTO(Authority authority) {
        return new AuthorityResponse(
                authority.getId(),
                authority.getName(),
                authority.getRole(),
                authority.getWardId()
        );
    }
}
