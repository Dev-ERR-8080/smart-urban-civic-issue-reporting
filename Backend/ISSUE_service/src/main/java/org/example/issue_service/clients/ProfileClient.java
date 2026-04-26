package org.example.issue_service.clients;


import org.example.issue_service.model.DTO.AuthorityResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "USER-PROFILE-SERVICE")
public interface ProfileClient {
    // This calls the internal endpoint you created
    @GetMapping("/internal/users/{userId}/profileStatus")
    Boolean getStatusOfUserProfile(@PathVariable("userId") Long userId);

    @GetMapping("/internal/authorities/ward/{wardId}")
    List<AuthorityResponse> getAuthoritiesByWard(@PathVariable("wardId") String wardId);

    @GetMapping("/internal/authorities/supervisor/{authorityId}")
    List<AuthorityResponse> getSupervisorByAuthorityId(@PathVariable("authorityId") String authorityId);


}
