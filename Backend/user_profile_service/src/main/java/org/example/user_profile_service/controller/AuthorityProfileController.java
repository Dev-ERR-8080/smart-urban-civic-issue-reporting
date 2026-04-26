package org.example.user_profile_service.controller;

import jakarta.validation.Valid;
import org.example.user_profile_service.model.Authority;
import org.example.user_profile_service.model.DTO.AuthorityCreateRequest;
import org.example.user_profile_service.model.DTO.AuthorityResponse;
import org.example.user_profile_service.service.AuthorityProfileService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/authorities")
public class AuthorityProfileController {


    private final AuthorityProfileService service;

    public AuthorityProfileController(AuthorityProfileService service) {
        this.service = service;
    }

    // Create authority
    @PostMapping
    public AuthorityResponse create(@RequestBody Authority authority) {
        return service.createAuthority(authority);
    }

    // Get all
    @GetMapping
    public List<AuthorityResponse> getAll() {
        return service.getAll();
    }

    // Get by ID
    @GetMapping("/{id}")
    public AuthorityResponse getById(@PathVariable Long id) {
        return service.getAuthority(id);
    }

    // Get by ward
    @GetMapping("/ward/{wardId}")
    public List<AuthorityResponse> getByWard(@PathVariable String wardId) {
        return service.getByWard(wardId);
    }

    // Get assignment bundle
    @GetMapping("/assign/{wardId}")
    public Map<String, Object> getAssignment(@PathVariable String wardId) {
        return service.getAuthoritiesForWard(wardId);
    }

    // Get supervisor
    @GetMapping("/supervisor/{id}")
    public Authority getSupervisor(@PathVariable Long id) {
        return service.findSupervisor(id);
    }

    // Deactivate
    @PutMapping("/deactivate/{id}")
    public String deactivate(@PathVariable Long id) {
        service.deactivate(id);
        return "Authority deactivated";
    }

}
